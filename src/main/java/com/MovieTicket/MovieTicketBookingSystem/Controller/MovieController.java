package com.MovieTicket.MovieTicketBookingSystem.Controller;

import com.MovieTicket.MovieTicketBookingSystem.DTO.MovieDto;
import com.MovieTicket.MovieTicketBookingSystem.Service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//MovieController = Kaunsi movie chal rahi hai.

@RequiredArgsConstructor
@RestController

@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MovieDto> AddMovie(@Valid @RequestBody MovieDto movieDto){
         MovieDto addMovie  = movieService.AddMovie(movieDto);
         return new ResponseEntity<>(addMovie, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
    @GetMapping
    public ResponseEntity<List<MovieDto>> getAllMovie(){
       List< MovieDto> getMovie = movieService.getAllMovie();
        return new ResponseEntity<>(getMovie,HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id){
         movieService.deleteMovie(id);
         return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
