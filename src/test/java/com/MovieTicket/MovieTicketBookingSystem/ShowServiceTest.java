package com.MovieTicket.MovieTicketBookingSystem;


import com.MovieTicket.MovieTicketBookingSystem.DTO.SeatStatusDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;
import com.MovieTicket.MovieTicketBookingSystem.Service.SeatLockService;
import com.MovieTicket.MovieTicketBookingSystem.Service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShowServiceTest {

    @Mock
    private SeatRepo seatRepo;

    @Mock
    private SeatLockService seatLockService;

    @InjectMocks
    private ShowService showService;

    private SeatEntity bookedSeat;
    private SeatEntity lockedSeat;
    private SeatEntity availableSeat;


    @BeforeEach
    void setUp(){
        bookedSeat = new SeatEntity();
        bookedSeat.setSeatNumber("S1");
        bookedSeat.setPrice(new BigDecimal("250.00"));
        bookedSeat.setBooked(true);

        lockedSeat = new SeatEntity();
        lockedSeat.setSeatNumber("S2");
        lockedSeat.setPrice(new BigDecimal("250.00"));
        lockedSeat.setBooked(false);

        availableSeat = new SeatEntity();
        availableSeat.setSeatNumber("S3");
        availableSeat.setPrice(new BigDecimal("250.00"));
        availableSeat.setBooked(false);
    }

    @Test
    void getSeatsByShow_ReturnsBookedLockedAndAvailableStatuses(){
        Long showId = 1L;
        List<SeatEntity> seats = List.of(bookedSeat,lockedSeat,availableSeat);

        when(seatRepo.findByShowIdOrderByIdAsc(showId)).thenReturn(seats);
        when(seatLockService.isSeatLocked(showId,"S2")).thenReturn(true);
        when(seatLockService.isSeatLocked(showId,"S3")).thenReturn(false);

        List<SeatStatusDto> res = showService.getSeatByShow(showId);

        assertEquals(3,res.size());

        // S1 -> BOOKED (DB mein booked = true)
        assertEquals("S1",res.get(0).getSeatNumber());
        assertEquals("BOOKED",res.get(0).getStatus());

        // S2 -> LOCKED (DB mein booked = false, Redis mein locked = true)
        assertEquals("S2", res.get(1).getSeatNumber());
        assertEquals("LOCKED", res.get(1).getStatus());

        // S3 -> AVAILABLE (DB mein booked = false, Redis mein locked = false)
        assertEquals("S3", res.get(2).getSeatNumber());
        assertEquals("AVAILABLE", res.get(2).getStatus());

        verify(seatLockService, never()).isSeatLocked(showId, "S1");
        verify(seatLockService, times(1)).isSeatLocked(showId, "S2");
        verify(seatLockService, times(1)).isSeatLocked(showId, "S3");

    }

    @Test
     void getSeatsByShow_NoSeatsFound_ThrowException(){
         Long showId = 99L;

         when(seatRepo.findByShowIdOrderByIdAsc(showId)).thenReturn(Collections.emptyList());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                ()-> showService.getSeatByShow(showId));

        assertTrue(ex.getMessage().contains("No seats found for show ID:99"));
        verify(seatLockService,never()).isSeatLocked(anyLong(),anyString());
    }

}
