package com.MovieTicket.MovieTicketBookingSystem.Repository;

import com.MovieTicket.MovieTicketBookingSystem.Entity.SeatEntity;
import org.reactivestreams.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepo extends JpaRepository<SeatEntity,Long> {
    Optional<SeatEntity> findByShowIdAndSeatNumber(Long showId, String seatNumber);

    List<SeatEntity> findByShowIdOrderByIdAsc(Long showId);
}
