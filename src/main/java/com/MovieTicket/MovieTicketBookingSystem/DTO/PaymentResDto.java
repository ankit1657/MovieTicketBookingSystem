package com.MovieTicket.MovieTicketBookingSystem.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor



public class PaymentResDto {
    private Long paymentId;
    private String transactionId;
    private BigDecimal amount;
    private String paymentMode;
    private String status;
    private LocalDateTime paymentTime;
}
