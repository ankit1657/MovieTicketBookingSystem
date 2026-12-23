package com.MovieTicket.MovieTicketBookingSystem.Repository;

import com.MovieTicket.MovieTicketBookingSystem.Entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface BookingRepo extends JpaRepository<BookingEntity,Long> {



    List<BookingEntity> findByUserUserName(String userName);
}
