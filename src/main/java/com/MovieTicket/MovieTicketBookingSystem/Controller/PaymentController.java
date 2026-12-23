package com.MovieTicket.MovieTicketBookingSystem.Controller;


import com.MovieTicket.MovieTicketBookingSystem.DTO.BookingResDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.PaymentReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.PaymentResDto;
import com.MovieTicket.MovieTicketBookingSystem.Service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/pay")
    public ResponseEntity<BookingResDto> makePayment(@Valid @RequestBody PaymentReqDto reqDto,
                                                     Authentication auth){
        BookingResDto bookedTicket = paymentService.makePayment(reqDto,auth.getName());
        return new ResponseEntity<>(bookedTicket, HttpStatus.CREATED);

    }

    // apni saari payment history (succes + failed ) dekho

    @PreAuthorize("hasAnyRole('USER',ADMIN)")
    @GetMapping("/my")
    public ResponseEntity<List<PaymentResDto>> getMyPaymentHist(Authentication auth){
        List<PaymentResDto> seeAllPaymentHist = paymentService.getMyPaymentHist(auth.getName());
        return new ResponseEntity<>(seeAllPaymentHist,HttpStatus.OK);
    }

}
