package com.example.application_tickets.respository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.application_tickets.model.Sessions;
import java.util.List;


@Repository
public interface SessionRepository extends JpaRepository<Sessions, Long>{
    public List<Sessions>  findByMovieId(Long id);
}
