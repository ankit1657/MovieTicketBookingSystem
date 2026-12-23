package com.MovieTicket.MovieTicketBookingSystem.Config;

import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Repository.UserRepo;
import com.MovieTicket.MovieTicketBookingSystem.Service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@RequiredArgsConstructor
@Component

public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;

    private final UserRepo userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // 1. Google se User ki details nikalna
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // 2. Check karein: Kya user pehle se DB me hai?
        UserEntity user = userRepository.findByUserName(name).orElseGet(() -> {
            // Agar pehli baar aaya hai toh DB me save karein
            UserEntity newUser = new UserEntity();
            newUser.setUserName(name);
            newUser.setEmail(email);

            // Google user ke paas password nahi hota, isliye random dummy password daal dete hain
            // Plain dummy string (Isse password4j ka error hamesha ke liye khatam!)
            newUser.setPassword("OAUTH2_USER_" + UUID.randomUUID());
            newUser.setAge(0);
            newUser.setRole("ROLE_USER"); // Google login users default to ROLE_USER
            return userRepository.save(newUser);
        });

        // 3. Apni app ka JWT Token banayein
        String token = jwtService.generateToken(user.getUserName());

        // 4. Client ko JSON me token return karein
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"token\": \"" + token + "\", \"message\": \"Google Login Successful!\"}");
    }
}
