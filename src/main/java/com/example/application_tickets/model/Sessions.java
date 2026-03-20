package com.example.application_tickets.model;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table(name = "sessisons")
public class Sessions {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    @Column(name = "session_time")
    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime localdatetime;

    @JsonManagedReference
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Tickets> tickets;
    
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movies movie; 



    public Sessions(){}


    public void setTickets(List<Tickets> tickets){
        this.tickets = tickets;
    }
    public List<Tickets> getTickets(){
        return this.tickets;
    }


    public Long getId(){return this.id;}
    public LocalDateTime getLocaldatetime(){return this.localdatetime;}
    public Movies getMovie(){return this.movie;}



    public void setId(Long id){this.id = id;}
    public void setMovie(Movies movie){this.movie = movie;}
    public void setLocaldatetime(LocalDateTime localDateTime){this.localdatetime = localDateTime;}
    
}
