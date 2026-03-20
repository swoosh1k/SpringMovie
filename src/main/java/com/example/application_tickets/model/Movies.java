package com.example.application_tickets.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table(name = "Movies")
public class Movies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 
    private String title; 
    private String imageUrl;
    private String genre;  
    

    @JsonManagedReference
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Sessions> sessions = new ArrayList<>();

    public List<Sessions> getSessions() {
        return sessions;
    }


    public void setSessions(List<Sessions> sessions) {
        this.sessions = sessions;
    }


    public Movies(){}


    public Movies( String title, String imageUrl, String genre)
    {
        this.genre = genre; 
        this.title = title; 
        this.imageUrl = imageUrl; 
    }

    public String getTitle(){return title;}
    public Long getId(){return id;}
    public String getGenre(){return genre;}
    public String getImageUrl(){return imageUrl;}


    public void setName(String title){this.title = title;}
    public void setImageUrl(String imageUrl){this.imageUrl = imageUrl;}
    public void setId(Long id){this.id = id;}
    public void setGenre(String genre){this.genre = genre;}
}
