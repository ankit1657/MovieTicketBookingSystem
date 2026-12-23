package com.MovieTicket.MovieTicketBookingSystem.Repository;

import com.MovieTicket.MovieTicketBookingSystem.Entity.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepo extends JpaRepository<MovieEntity,Long> {
}
