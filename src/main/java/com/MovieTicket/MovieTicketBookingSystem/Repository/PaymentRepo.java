package com.MovieTicket.MovieTicketBookingSystem.Repository;

import com.MovieTicket.MovieTicketBookingSystem.Entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface PaymentRepo extends JpaRepository<PaymentEntity,Long> {
    List<PaymentEntity> findByUserUserName(String userName);
    Optional<PaymentEntity> findByTransactionId(String transactionId);

}
