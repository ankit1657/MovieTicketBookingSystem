package com.MovieTicket.MovieTicketBookingSystem.Service;

import com.MovieTicket.MovieTicketBookingSystem.DTO.MovieDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.MovieEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.MovieRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class MovieService {

    private final MovieRepo movieRepo;


    @CacheEvict(value = "movies", allEntries = true)
    public MovieDto AddMovie(@Valid MovieDto dto) {
        MovieEntity movie = new MovieEntity();
        movie.setTitle(dto.getTitle());
        movie.setGenre(dto.getGenre());
        movie.setDurationMinutes(dto.getDurationMinutes());
        movie.setLanguage(dto.getLanguage());

        // db me save krna
        MovieEntity saved = movieRepo.save(movie);

        // db se nikalkar dto me save krna


        return mapTODto(saved);
    }

    @Cacheable(value = "movies")
    public List<MovieDto> getAllMovie() {

        System.out.println("DB Hit : Fetching all movies ");

        List<MovieEntity> movieList = movieRepo.findAll();
        return movieList.stream()
                .map(this:: mapTODto)
                .toList();

    }

    // entity to dto
    private MovieDto mapTODto(MovieEntity movie) {

        MovieDto resDto = new MovieDto();
        resDto.setId(movie.getId());
        resDto.setTitle(movie.getTitle());
        resDto.setGenre(movie.getGenre());
        resDto.setDurationMinutes(movie.getDurationMinutes());
        resDto.setLanguage(movie.getLanguage());
        return resDto;
    }


    @CacheEvict(value = "movies", allEntries = true)
    public void deleteMovie(Long id) {
        if(!movieRepo.existsById(id)){
            throw new ResourceNotFoundException("Movie not found:  " + id);
        }
        movieRepo.deleteById(id);
    }
}
