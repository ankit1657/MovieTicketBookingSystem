package com.MovieTicket.MovieTicketBookingSystem.Entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "bookings")

public class BookingEntity {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)

private Long id;


@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id" ,nullable = false)
private UserEntity user;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "seat_id", nullable = false)
private SeatEntity seat;


@Column(nullable = false, unique = true)
private String transactionId;

private BigDecimal amountPaid;
private LocalDateTime bookingTime;
private String status;  // canceld or confirme
    private String paymentStatus;
}
