package com.example.application_tickets.model;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;


@Entity 
@Table(name = "tickets")
public class Tickets{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "session_id")
    private Sessions session; 


    private double price; 
    private boolean isAvailable;

    


    
    public boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public Tickets(double price,  Sessions session, boolean isAvailable){
        this.isAvailable = isAvailable; 
        this.price = price; 
        this.session = session; 
    }

    public Tickets(){}


    public void setSession(Sessions session){this.session = session;}
    public void setId(Long id){this.id = id;}
    public void setPrice(double price){this.price = price;}


    public Sessions getSession(){return this.session;}
    public double getPrice(){return this.price;}
    public long getId(){return this.id;}


}