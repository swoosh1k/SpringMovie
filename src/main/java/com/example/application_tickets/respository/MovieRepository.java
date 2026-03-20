package com.example.application_tickets.respository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.application_tickets.model.Movies;



@Repository 
public interface MovieRepository extends JpaRepository<Movies, Long>{
    public Movies  findByTitle(String title);
    
}  
