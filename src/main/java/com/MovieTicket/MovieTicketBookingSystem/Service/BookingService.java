package com.MovieTicket.MovieTicketBookingSystem.Service;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.BookingEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.PaymentEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.BookingRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.PaymentRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service

public class BookingService {
    private  final BookingRepo bookingRepo;
    private final SeatRepo seatRepo;
    private final SeatLockService seatLockService;
    private final PaymentRepo paymentRepo;
    private final EmailService emailService;


    // Step 1: Seat ko 10 min ke liye Redis mein lock karo
    public String lockSeat(long showId, String seatNumber, String name) {

        SeatEntity seat = seatRepo.findByShowIdAndSeatNumber(showId,seatNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Seat not found" + seatNumber));

        if(seat.isBooked()){
            throw new RuntimeException("Seat" + seatNumber + " is already booked!");
        }

        boolean locked = seatLockService.lockSeat(showId,seatNumber,name);

        if(!locked){
            throw new RuntimeException("Seat" + seatNumber + "is currently locked by another person");
        }
        return "Seat" + seatNumber + "locked for 10 minutes , Complete booking now,";
    }


//ke andar se automatically call hoga jab Payment SUCCESS hogi
    @Transactional
    public BookingResDto createBookingAfterPayment(SeatEntity seat, UserEntity user, PaymentEntity savedPayment) {

        seat.setBooked(true);
        seatRepo.save(seat);

        BookingEntity booking = new BookingEntity();
        booking.setUser(user);
        booking.setSeat(seat);
        booking.setTransactionId(savedPayment.getTransactionId());
        booking.setAmountPaid(seat.getPrice());
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus(savedPayment.getStatus());

        BookingEntity saved = bookingRepo.save(booking);

        seatLockService.unlockSeat(seat.getShow().getId() , seat.getSeatNumber());

         // Background mein confirmation email bhejo
        emailService.sendBookingConfirmationEmail(user.getEmail(), saved);

        return mapToDto(saved);
    }


    public List<BookingResDto> getMyBookings(String userName) {

        List<BookingEntity> bookingList = bookingRepo.findByUserUserName(userName);

        return bookingList.stream()
                .map(this::mapToDto)
                .toList();
    }

   @Transactional
    public  BookingResDto cancelBooking(Long bookingId, String userName) {

        //booking db
    BookingEntity booking = bookingRepo.findById(bookingId)
            .orElseThrow(()->new ResourceNotFoundException("Booking not found with ID:" + bookingId));

    // koi dusra user kisi aur ki ticket cancel na kr de
       if(!booking.getUser().getUserName().equals(userName)){
           throw new RuntimeException("You are not authorized to cancel the ticket!");
       }

       // double cancel check
       if("CANCELLED".equals(booking.getStatus())){
           throw  new RuntimeException("Booking is already cancelled!");
       }

       //Show start hone ke baad cancel nahi hoga

       LocalDateTime showTime = booking.getSeat().getShow().getShowTime();
       if(LocalDateTime.now().isAfter(showTime)){
           throw new RuntimeException("Cannot cancel ticket after the show has already started!");
       }

       // saet waps available kr do
       SeatEntity seat = booking.getSeat();
       seat.setBooked(false);
       seatRepo.save(seat);

       booking.setStatus("CANCELLED");
       booking.setPaymentStatus("REFUNDED");
       BookingEntity updateBooking = bookingRepo.save(booking);

       // payemnt talble me bhi status refunded update
       paymentRepo.findByTransactionId(booking.getTransactionId()).ifPresent(payment->{

            payment.setStatus("REFUNDED");
            paymentRepo.save(payment);
       });


       // Background mein cancellation & refund email bhejo
       emailService.sendBookingCancellationEmail(booking.getUser().getEmail(), updateBooking);
       return mapToDto(updateBooking);

    }


    private BookingResDto mapToDto(BookingEntity b) {
        return new BookingResDto(
                b.getId(),
                b.getSeat().getShow().getMovie().getTitle(),
                b.getSeat().getShow().getTheaterName(),
                b.getSeat().getSeatNumber(),
                b.getAmountPaid(),
                b.getStatus(),
                b.getTransactionId(),
                b.getPaymentStatus(),
                b.getBookingTime()
        );
    }
}

