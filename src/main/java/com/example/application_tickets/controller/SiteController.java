package com.example.application_tickets.controller;
import com.example.application_tickets.model.Payments.PaymentStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.example.application_tickets.respository.MovieRepository;
import com.example.application_tickets.respository.PaymentsRepository;
import com.example.application_tickets.respository.TicketRepository;
import com.example.application_tickets.model.Movies;
import com.example.application_tickets.model.Payments;
import com.example.application_tickets.model.Sessions;
import com.example.application_tickets.model.Tickets;
import jakarta.transaction.Transactional;
import com.example.application_tickets.respository.SessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class SiteController{
    
    @Autowired 
  
    private final SessionRepository sessionRepository;
    private final TicketRepository ticketRepository;
    private final MovieRepository movieRepository; 

    public SiteController(TicketRepository ticketRepository, MovieRepository movieRepository, SessionRepository sessionRepository) {
        this.ticketRepository = ticketRepository;
        this.movieRepository = movieRepository;
        this.sessionRepository = sessionRepository;

    }


    @GetMapping("/all_sessions")
    public List<Sessions> all_sessions(){
        return sessionRepository.findAll(); 
    }

    @GetMapping("/all_movies")
    public List<Movies> all_movies(){
        return movieRepository.findAll();
    }




    @Transactional
    @PostMapping("/create_session")
    public Sessions create_session(@RequestBody Map<String, String> data){
        String time = String.valueOf(data.get("session_time"));
        LocalTime local = LocalTime.parse(time);
        LocalDateTime localdatetime = LocalDateTime.of(LocalDate.now(), local);
        Long movie_id = Long.parseLong(data.get("movie_id").toString());
        Movies  movie = movieRepository.findById(movie_id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film didnt found "));
        Sessions session = new Sessions();
        session.setLocaldatetime(localdatetime);
        session.setMovie(movie);
        List<Tickets> tickets = new ArrayList<>();
        Sessions created_session =sessionRepository.save(session);
        for(int i =0; i < 30; i++){
           tickets.add(new Tickets(30, created_session, true));

        }
        ticketRepository.saveAll(tickets);
        return created_session; 

    }


    
    

    @GetMapping("/get_tickets/{session_id}")
    public List<Tickets> get_session_tickets(@PathVariable Long session_id){
        List<Tickets> tickets = ticketRepository.findBySessionId(session_id);
        return tickets; 
    }

    @PostMapping("/create_movie")
    public Movies create_movie(@RequestBody Map<String, String> data){
        String title = data.get("title");
        String imageUrl = data.get("imageUrl");
        String genre = data.get("genre");
        Movies movie =new Movies(title, imageUrl, genre);
        
        return movieRepository.save(movie);

    }
    

    
    
    




    

    






    
}
