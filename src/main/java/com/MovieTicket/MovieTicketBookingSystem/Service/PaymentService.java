package com.MovieTicket.MovieTicketBookingSystem.Service;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.PaymentReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.PaymentResDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.PaymentEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.PaymentRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PaymentService {

    private final PaymentRepo paymentRepo;
    private final UserRepo userRepo;
    private final SeatRepo seatRepo;
    private final SeatLockService seatLockService;
    private final BookingService bookingService;


    //Payment karo aur SUCCESS hote hi automatically seat book kar do
    public BookingResDto makePayment(@Valid PaymentReqDto reqDto, String userName) {

        // redis lock check kro

        if(!seatLockService.isLockedByUser(reqDto.getShowId(), reqDto.getSeatNumber(),userName )){
                   throw new RuntimeException("Seat lock expired or not locked by you!");
        }

        // seat aur user db se nikalo

        SeatEntity seat = seatRepo.findByShowIdAndSeatNumber(reqDto.getShowId(),reqDto.getSeatNumber())
                .orElseThrow(()-> new ResourceNotFoundException("Seat not found:" + reqDto.getSeatNumber() ));

        if(seat.isBooked()){
            throw new RuntimeException("Seat already booked");
        }


        UserEntity user = userRepo.findByUserName(userName)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+ userName));

        //Payment save karo (amount DB ke seat.getPrice() se aayega)
        PaymentEntity payment = new PaymentEntity();
        payment.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0,8).toUpperCase());
        payment.setAmount(seat.getPrice());
        payment.setPaymentMode(reqDto.getPaymentMode().toUpperCase());
        payment.setStatus(reqDto.isSimulateSuccess() ? "SUCCESS" :"FAILED");
        payment.setPaymentTime(LocalDateTime.now());
        payment.setUser(user);


        PaymentEntity savedPayment = paymentRepo.save(payment);

        if("FAILED".equals(savedPayment.getStatus())){
            throw new RuntimeException("Payment FAILED! Transaction Id:" + savedPayment.getTransactionId());
        }

     //Payment SUCCESS -> Automatically ticket book kar do!
        return bookingService.createBookingAfterPayment(seat,user,savedPayment);
    }

    public List<PaymentResDto> getMyPaymentHist(String userName) {

        List<PaymentEntity> paymentList = paymentRepo.findByUserUserName(userName);
         return paymentList.stream()
                 .map(this::mapToDto)
                 .toList();
    }

    private PaymentResDto mapToDto(PaymentEntity p) {
        return new PaymentResDto(

                p.getId(),
                p.getTransactionId(),
                p.getAmount(),
                p.getPaymentMode(),
                p.getStatus(),
                p.getPaymentTime()
        );
    }
}
