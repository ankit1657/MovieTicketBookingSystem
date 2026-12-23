package com.MovieTicket.MovieTicketBookingSystem.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ShowReqDto {

    @NotNull
    private Long movieId;

    @NotBlank
    private String theaterName;

    @NotNull
    private LocalDateTime showTime;

    @Min(1)
    @NotNull
    private Integer totalSeats;

    @Positive
    @NotNull
    private BigDecimal price;
}
