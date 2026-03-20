package com.example.application_tickets.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table(name = "payments")
public class Payments {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }


    @ManyToOne
    private Users user;

    public Users getUser() {
        return user;
    }


    public void setUser(Users user) {
        this.user = user;
    }

    @OneToMany
    @JoinTable(
        name = "payments_tickets",
        joinColumns = @JoinColumn(name = "payments_id"),
        inverseJoinColumns = @JoinColumn(name = "tickets_id") 
    )
    private List<Tickets> tickets;


    public List<Tickets> getTickets() {
        return tickets;
    }


    public void setTickets(List<Tickets> tickets) {
        this.tickets = tickets;
    }


    private LocalDateTime created_at;
    public LocalDateTime getCreated_at() {
        return created_at;
    }


    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }


    private LocalDateTime expired_at; 


    public LocalDateTime getExpired_at() {
        return expired_at;
    }


    public void setExpired_at(LocalDateTime expired_at) {
        this.expired_at = expired_at;
    }


    @Enumerated(EnumType.STRING)
    private PaymentStatus status; 


    public PaymentStatus getStatus() {
        return status;
    }


    public void setStatus(PaymentStatus status) {
        this.status = status;
    }


    public Payments(){
        this.created_at = LocalDateTime.now();
        this.expired_at = this.created_at.plusMinutes(15);
        this.status = PaymentStatus.BOOKED;
    }


    public enum PaymentStatus{
        BOOKED,
        PENDING,
        PAID,
        EXPIRED,
        CANCELLED
    }

}
