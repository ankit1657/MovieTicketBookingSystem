package com.MovieTicket.MovieTicketBookingSystem.DTO;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PaymentReqDto {

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotBlank(message = "Seat number is required")
    private String seatNumber;

    @NotBlank(message = "Payment mode is required (UPI, CARD, NET_BANKING )")
    private String paymentMode;


    // Postman mein testing ke liye: true = Payment Success, false = Payment Failed
    private boolean simulateSuccess;
}
