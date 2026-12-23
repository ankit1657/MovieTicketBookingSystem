package com.MovieTicket.MovieTicketBookingSystem.Controller;


import com.MovieTicket.MovieTicketBookingSystem.DTO.AuthResDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.LoginResDto;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Service.JwtService;
import com.MovieTicket.MovieTicketBookingSystem.Service.TokenBlackListService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController

public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlackListService tokenBlackListService;


    @PostMapping("/login")
    public ResponseEntity<AuthResDto> login(@RequestBody LoginResDto loginResDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginResDto.getUserName(), loginResDto.getPassWord())
        );

        if (authentication.isAuthenticated()) { // Sahi variable aur spelling
            String token = jwtService.generateToken(loginResDto.getUserName());
            return new ResponseEntity<>(new AuthResDto(token), HttpStatus.OK);
        } else {
            throw new ResourceNotFoundException("Invalid Credential");
        }
    }

    @PostMapping("/logout-user")
    public ResponseEntity<String> logout(HttpServletRequest request){
        String authHeader = request.getHeader("Authorization");
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            String token = authHeader.substring(7);
            long remainingTime = jwtService.getRemainingExpiration(token);
            tokenBlackListService.blacklistToken(token,remainingTime);
        }
        return ResponseEntity.ok("Logged out successfully!");
    }

}
