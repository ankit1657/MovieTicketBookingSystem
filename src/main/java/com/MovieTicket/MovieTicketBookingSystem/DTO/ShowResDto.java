package com.MovieTicket.MovieTicketBookingSystem.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ShowResDto implements Serializable {

    private Long id;
    private String movieTitle;
    private String theaterName;
    private LocalDateTime showTime;
    private String organizerName;


}
