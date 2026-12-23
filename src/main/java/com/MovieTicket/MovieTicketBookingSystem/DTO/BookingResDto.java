package com.MovieTicket.MovieTicketBookingSystem.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class BookingResDto {

    private  Long bookingId;
    private String movieTitle;
    private String theaterName;
    private String seatNumber;
    private BigDecimal amountPaid;
    private String status;
    private String transactionId;
    private String paymentStatus;
    private LocalDateTime bookingTime;
}
