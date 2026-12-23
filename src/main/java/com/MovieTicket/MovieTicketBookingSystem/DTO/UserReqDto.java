package com.MovieTicket.MovieTicketBookingSystem.DTO;


import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserReqDto {


    @NotBlank(message = "UserName is required")
    @Size(min = 2 , max = 10, message = "UserName must be 2 to 10 character")
    private String userName;

    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password  must be at least 6 characters long ")
    private String password;

    @NotNull(message = "Age is required")
    @Min(value = 18 , message ="Minimum age is  18")
    private int age;

    @Email(message = "Email is required")
    private String email;
    private String role;
}
