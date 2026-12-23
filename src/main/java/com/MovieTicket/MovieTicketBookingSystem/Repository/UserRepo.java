package com.MovieTicket.MovieTicketBookingSystem.Repository;

import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepo extends JpaRepository<UserEntity,Long> {

   Optional<UserEntity> findByUserName(String userName);
}
