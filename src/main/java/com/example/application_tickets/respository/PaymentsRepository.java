package com.example.application_tickets.respository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.application_tickets.model.Payments;

public interface PaymentsRepository extends JpaRepository<Payments, Long>{
    Payments findByUserIdAndTicketsId(Long userId, Long ticketsId);
    List<Payments> findByUserId(Long userId);
}
