package com.MovieTicket.MovieTicketBookingSystem;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.*;
import com.MovieTicket.MovieTicketBookingSystem.Repository.BookingRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.PaymentRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;
import com.MovieTicket.MovieTicketBookingSystem.Service.BookingService;
import com.MovieTicket.MovieTicketBookingSystem.Service.EmailService;
import com.MovieTicket.MovieTicketBookingSystem.Service.SeatLockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private SeatRepo seatRepo;

    @Mock
    private BookingRepo bookingRepo;

    @Mock
    private PaymentRepo paymentRepo;

    @Mock
    private SeatLockService seatLockService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private BookingService bookingService;

    private UserEntity user;
    private MovieEntity movie;
    private ShowEntity show;
    private SeatEntity seat;


    @BeforeEach
    void setUp(){
        user = new UserEntity();
         user.setUserName("Ankit");
         user.setEmail("ankit@gmail.com");

         movie = new MovieEntity();
         movie.setTitle("OM");

         show = new ShowEntity();
         show.setId(1L);
         show.setTheaterName("PVR PATNA ");
         show.setMovie(movie);
         show.setShowTime(LocalDateTime.now().plusDays(1));


         seat = new SeatEntity();
         seat.setId(10L);
         seat.setSeatNumber("S1");
         seat.setPrice(new BigDecimal("250.00"));
         seat.setBooked(false);
         seat.setShow(show);
    }

    @Test
    void lockSeat_Success(){
        when(seatRepo.findByShowIdAndSeatNumber(1L,"S1")).thenReturn(Optional.of(seat));

        when(seatLockService.lockSeat(1L,"S1","Ankit")).thenReturn(true);
        String res = bookingService.lockSeat(1L,"S1","Ankit");

        assertTrue(res.contains("locked for 10 minutes"));
        verify(seatLockService,times(1)).lockSeat(1L,"S1","Ankit");

    }

    @Test
    void lockeSeat_AlreadyBooked_ThrowException(){
        seat.setBooked(true);
        when(seatRepo.findByShowIdAndSeatNumber(1L,"S1")).thenReturn(Optional.of(seat));

        RuntimeException ex = assertThrows(RuntimeException.class,()->
                bookingService.lockSeat(1L,"S1","Ankit"));

        assertTrue(ex.getMessage().contains("already booked"));
        verify(seatLockService,never()).lockSeat(any(),any(),any());
    }


    @Test
    void createBookingAfterPayment_Success() {
        PaymentEntity payment = new PaymentEntity();
        payment.setTransactionId("TXN-12345678");
        payment.setStatus("SUCCESS");

        BookingEntity savedBooking = new BookingEntity();
        savedBooking.setId(100L);
        savedBooking.setUser(user);
        savedBooking.setSeat(seat);
        savedBooking.setTransactionId("TXN-12345678");
        savedBooking.setAmountPaid(seat.getPrice());
        savedBooking.setStatus("CONFIRMED");
        savedBooking.setPaymentStatus("SUCCESS");
        savedBooking.setBookingTime(LocalDateTime.now());

        when(bookingRepo.save(any(BookingEntity.class))).thenReturn(savedBooking);

        BookingResDto result = bookingService.createBookingAfterPayment(seat, user, payment);

        assertEquals("CONFIRMED", result.getStatus());
        assertEquals("S1", result.getSeatNumber());
        assertTrue(seat.isBooked());
        verify(seatRepo, times(1)).save(seat);
        verify(seatLockService, times(1)).unlockSeat(1L, "S1");
        verify(emailService, times(1)).sendBookingConfirmationEmail(eq("ankit@gmail.com"),any(BookingEntity.class));
    }


    @Test
    void cancelBooking_Success() {
        seat.setBooked(true);

        BookingEntity booking = new BookingEntity();
        booking.setId(100L);
        booking.setUser(user);
        booking.setSeat(seat);
        booking.setTransactionId("TXN-12345678");
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("SUCCESS");

        PaymentEntity payment = new PaymentEntity();
        payment.setTransactionId("TXN-12345678");
        payment.setStatus("SUCCESS");

        when(bookingRepo.findById(100L)).thenReturn(Optional.of(booking));
        when(bookingRepo.save(any(BookingEntity.class))).thenReturn(booking);
        when(paymentRepo.findByTransactionId("TXN-12345678")).thenReturn(Optional.of(payment));

        BookingResDto result = bookingService.cancelBooking(100L, "Ankit");

        assertEquals("CANCELLED", result.getStatus());
        assertEquals("REFUNDED", result.getPaymentStatus());
        assertFalse(seat.isBooked());
        assertEquals("REFUNDED", payment.getStatus());
        verify(paymentRepo, times(1)).save(payment);
    }


    @Test
    void cancelTicket_WrongUser_ThrowException(){
        BookingEntity booking = new BookingEntity();
        booking.setId(100L);
        booking.setUser(user);

        when(bookingRepo.findById(100L)).thenReturn(Optional.of(booking));

        RuntimeException ex = assertThrows(RuntimeException.class,()->
                bookingService.cancelBooking(100L,"OtherUser"));

        assertTrue(ex.getMessage().contains("not authorized"));
        verify(seatRepo,never()).save(any());
    }

}
