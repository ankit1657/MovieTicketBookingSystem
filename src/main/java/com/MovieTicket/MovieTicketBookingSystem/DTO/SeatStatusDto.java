package com.MovieTicket.MovieTicketBookingSystem.DTO;

import jdk.jfr.Name;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class SeatStatusDto {

    private String seatNumber;
    private BigDecimal price;
    private String status; // AVAILABLE , LOCKED,BOOKED
}
