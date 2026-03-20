package com.example.application_tickets.service;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.application_tickets.model.Payments;
import com.example.application_tickets.model.Tickets;
import com.example.application_tickets.model.Payments.PaymentStatus;
import com.example.application_tickets.respository.PaymentsRepository;
import com.example.application_tickets.respository.TicketRepository;

import jakarta.transaction.Transactional;

@Service
public class ReservationCleanupService{
    @Autowired
    private PaymentsRepository paymentrepository; 
    @Autowired 
    private TicketRepository ticketRepository;

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void cleanup(){
        LocalDateTime now = LocalDateTime.now();
        List<Payments> expired_payments = paymentrepository.findAll().stream().filter(p-> p.getStatus() == PaymentStatus.BOOKED).filter(p-> p.getExpired_at() != null && p.getExpired_at().isBefore(now)).toList();
        for(Payments p: expired_payments){
            p.setStatus(PaymentStatus.CANCELLED);
            for(Tickets t: p.getTickets()){
                t.setIsAvailable(true);
            }
            ticketRepository.saveAll(p.getTickets());
            paymentrepository.save(p);

        }
    }
}