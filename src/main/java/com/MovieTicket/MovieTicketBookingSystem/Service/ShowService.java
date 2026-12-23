package com.MovieTicket.MovieTicketBookingSystem.Service;


import com.MovieTicket.MovieTicketBookingSystem.DTO.SeatStatusDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.ShowReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.ShowResDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.MovieEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.ShowEntity;
import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.MovieRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.SeatRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.ShowRepo;
import com.MovieTicket.MovieTicketBookingSystem.Repository.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ShowService {

    private final ShowRepo showRepo;
    private final MovieRepo movieRepo;
    private final SeatRepo seatRepo;
    private final UserRepo userRepo;
    private final SeatLockService seatLockService;

   @Transactional
   @CacheEvict(value = "shows",allEntries = true)
    public ShowResDto createShow(@Valid ShowReqDto dto, String organizerName) {

       MovieEntity movie = movieRepo.findById(dto.getMovieId())
               .orElseThrow(() ->new ResourceNotFoundException("Movie not found " + dto.getMovieId()));

       UserEntity organizer = userRepo.findByUserName(organizerName)
               .orElseThrow(() -> new ResourceNotFoundException("organizer not found" + organizerName));

       ShowEntity show = new ShowEntity();
       show.setTheaterName(dto.getTheaterName());
       show.setShowTime(dto.getShowTime());
       show.setMovie(movie);
       show.setOrganizer(organizer);

       ShowEntity savedshow = showRepo.save(show);

       // seat auto generate
       List<SeatEntity> seatList = new ArrayList<>();
       for(int i =1;i <= dto.getTotalSeats();i++){
           SeatEntity seat = new SeatEntity();

           seat.setSeatNumber("S" + i);
           seat.setPrice(dto.getPrice());
           seat.setBooked(false);
           seat.setShow(savedshow);
           seatList.add(seat);
       }
    seatRepo.saveAll(seatList);
       
       return mapToDto(savedshow);
    }

    private ShowResDto mapToDto(ShowEntity show) {

       return new ShowResDto(
               show.getId(),
               show.getMovie().getTitle(),
               show.getTheaterName(),
               show.getShowTime(),
               show.getOrganizer().getUserName()

       );
    }

    @Cacheable(value = "shows" , key = "#movieId")
    public ShowResDto getShowByMovie(Long movieId) {
        System.out.println("DB Hit : fetching shows for movieId" + movieId);

        List<ShowEntity> showList = showRepo.findByMovieId(movieId);
         return (ShowResDto) showList.stream()
                 .map(this::mapToDto)
                 .toList();

    }

    // show id ke basis par seat check hai ki nhi

    public List<SeatStatusDto> getSeatByShow(Long showId) {

       List<SeatEntity> seats = seatRepo.findByShowIdOrderByIdAsc(showId);

       if(seats.isEmpty()){
           throw new ResourceNotFoundException("No seats found for show ID:" + showId);
       }

       List<SeatStatusDto> seatStatusList = new ArrayList<>();

       for(int i =0;i<seats.size();i++){

           SeatEntity seat = seats.get(i);

           String status;

           if(seat.isBooked()){
               status = "BOOKED";
           }else if(seatLockService.isSeatLocked(showId,seat.getSeatNumber())){
                 status = "LOCKED";
       }else{
               status = "AVAILABLE";
           }

           SeatStatusDto dto = new SeatStatusDto();
           dto.setSeatNumber(seat.getSeatNumber());
           dto.setPrice(seat.getPrice());
           dto.setStatus(status);

           seatStatusList.add(dto);
    }
       return seatStatusList;
}
}