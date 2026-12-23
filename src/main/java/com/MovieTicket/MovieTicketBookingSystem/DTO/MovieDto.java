package com.MovieTicket.MovieTicketBookingSystem.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class MovieDto implements Serializable {

    private Long id;

    @NotBlank(message = "Movie title is Required")
    private String title;
    private String genre;
    private Integer durationMinutes;
    private String language;
}
