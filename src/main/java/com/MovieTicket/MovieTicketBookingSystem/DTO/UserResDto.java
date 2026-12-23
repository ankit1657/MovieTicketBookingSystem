package com.MovieTicket.MovieTicketBookingSystem.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UserResDto {

    private Long id;
    private String userName;
    private int age;
    private String email;
    private String role;

}
