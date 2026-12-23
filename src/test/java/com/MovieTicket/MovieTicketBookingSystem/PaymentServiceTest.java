package com.MovieTicket.MovieTicketBookingSystem;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.PaymentReqDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.PaymentEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Repository.PaymentRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.UserRepo;
import com.MovieTicket.MovieTicketBookingSystem.Service.BookingService;
import com.MovieTicket.MovieTicketBookingSystem.Service.PaymentService;
import com.MovieTicket.MovieTicketBookingSystem.Service.SeatLockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class PaymentServiceTest {

    @Mock
    private PaymentRepo paymentRepo;

    @Mock
    private SeatRepo seatRepo;

    @Mock
    private UserRepo userRepo;

    @Mock
    private SeatLockService seatLockService;

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private PaymentService paymentService;

    private SeatEntity seat;
    private UserEntity user;

    @BeforeEach
    void setUp(){
        seat = new SeatEntity();
        seat.setSeatNumber("S1");
        seat.setPrice(new BigDecimal("250.00"));
        seat.setBooked(false);

        user = new UserEntity();
        user.setUserName("ankit");
    }

    @Test
    void makePaymentAndBook_LockExpired_ThrowsException() {
        PaymentReqDto req = new PaymentReqDto(1L, "S1", "UPI", true);
        when(seatLockService.isLockedByUser(1L, "S1", "ankit")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentService.makePayment(req, "ankit"));

        assertTrue(ex.getMessage().contains("lock expired"));
        verify(paymentRepo, never()).save(any());
    }

    @Test
    void makePaymentAndBook_PaymentFailed_DoesNotBookSeat() {
        PaymentReqDto req = new PaymentReqDto(1L, "S1", "UPI", false);

        when(seatLockService.isLockedByUser(1L, "S1", "ankit")).thenReturn(true);
        when(seatRepo.findByShowIdAndSeatNumber(1L,"S1")).thenReturn(Optional.of(seat));
        when(userRepo.findByUserName("ankit")).thenReturn(Optional.of(user));
        when(paymentRepo.save(any(PaymentEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentService.makePayment(req, "ankit"));

        assertTrue(ex.getMessage().contains("Payment FAILED"));
        verify(paymentRepo, times(1)).save(any(PaymentEntity.class));
        verify(bookingService, never()).createBookingAfterPayment(any(), any(), any());
    }

    @Test
    void makePaymentAndBook_Success_TriggersAutoBooking() {
        PaymentReqDto req = new PaymentReqDto(1L, "S1", "UPI", true);

        BookingResDto expectedTicket = new BookingResDto();
        expectedTicket.setSeatNumber("S1");
        expectedTicket.setStatus("CONFIRMED");

        when(seatLockService.isLockedByUser(1L, "S1", "ankit")).thenReturn(true);
        when(seatRepo.findByShowIdAndSeatNumber(1L, "S1")).thenReturn(Optional.of(seat));
        when(userRepo.findByUserName("ankit")).thenReturn(Optional.of(user));
        when(paymentRepo.save(any(PaymentEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingService.createBookingAfterPayment(eq(seat), eq(user), any(PaymentEntity.class)))
                .thenReturn(expectedTicket);

        BookingResDto result = paymentService.makePayment(req, "ankit");

        assertEquals("CONFIRMED", result.getStatus());
        verify(bookingService, times(1)).createBookingAfterPayment(eq(seat), eq(user), any(PaymentEntity.class));
    }
}



