package com.example.application_tickets.respository;
import com.example.application_tickets.model.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


    @Repository
    public interface TicketRepository extends JpaRepository<Tickets, Long>  {
        public List<Tickets> findBySessionId(Long id);
    }
