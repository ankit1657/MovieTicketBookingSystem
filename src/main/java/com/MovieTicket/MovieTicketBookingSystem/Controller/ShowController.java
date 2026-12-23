package com.MovieTicket.MovieTicketBookingSystem.Controller;


import com.MovieTicket.MovieTicketBookingSystem.DTO.SeatStatusDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.ShowReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.ShowResDto;
import com.MovieTicket.MovieTicketBookingSystem.Service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// kab ShowController = Kahan aur kitne baje chal rahi hai.
@RequiredArgsConstructor
@RestController
@RequestMapping("/shows")
public class ShowController {

    private final ShowService showService;

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @PostMapping
    public ResponseEntity<ShowResDto> createShow(@Valid @RequestBody ShowReqDto showReqDto , Authentication authentication) {
          ShowResDto showDto = showService.createShow(showReqDto,authentication.getName());

          return new ResponseEntity<>(showDto, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
    @GetMapping("/movies/{movieId}")
    public ResponseEntity<ShowResDto> getShowByMovie(@PathVariable Long movieId){
        ShowResDto getShowMovieId = showService.getShowByMovie(movieId);
        return new ResponseEntity<>(getShowMovieId,HttpStatus.OK);
    }

@GetMapping("/{showId}/seats")
    public ResponseEntity<List<SeatStatusDto>> getSeatsByShow(@PathVariable Long showId){
        List<SeatStatusDto> liveSeatCheck = showService.getSeatByShow(showId);
        return new ResponseEntity<>(liveSeatCheck,HttpStatus.OK);
}


}
