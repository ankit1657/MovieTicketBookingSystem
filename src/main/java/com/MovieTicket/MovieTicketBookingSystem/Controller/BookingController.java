package com.MovieTicket.MovieTicketBookingSystem.Controller;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.Service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor
@RestController
@RequestMapping("/bookings")
public class BookingController {


    private final BookingService bookingService;
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/lock")
    public ResponseEntity<String > lockSeat(@RequestParam long showId,@RequestParam String seatNumber
                                              , Authentication auth){

        String lockMessage = bookingService.lockSeat(showId,seatNumber,auth.getName());
         return new ResponseEntity<>(lockMessage, HttpStatus.OK);

    }


    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/my")
    public ResponseEntity<List<BookingResDto>> getMyBookings(Authentication auth){
        List<BookingResDto> getMyBookingList = bookingService.getMyBookings(auth.getName());
        return new ResponseEntity<>(getMyBookingList,HttpStatus.OK);
    }


    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/cancel/{bookingId}")
    public ResponseEntity<BookingResDto> cancelBooking(@PathVariable Long bookingId,
                                                       Authentication auth){

        BookingResDto cancelBook = bookingService.cancelBooking(bookingId,auth.getName());
        return new ResponseEntity<>(cancelBook,HttpStatus.OK);
    }


}
