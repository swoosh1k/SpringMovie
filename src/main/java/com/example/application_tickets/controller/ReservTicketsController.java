package com.example.application_tickets.controller;
import com.example.application_tickets.model.Users;
import com.example.application_tickets.model.Payments.PaymentStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.example.application_tickets.respository.PaymentsRepository;
import com.example.application_tickets.respository.TicketRepository;
import com.example.application_tickets.model.Payments;
import com.example.application_tickets.model.Tickets;
import jakarta.transaction.Transactional;
import com.example.application_tickets.respository.UserRepository;
import com.example.application_tickets.service.PayPalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ReservTicketsController{
    

    @Autowired 
    private final PayPalService payPalService;
    private final PaymentsRepository paymentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository; 
    private final SimpMessagingTemplate simpMessagingTemplate;



    public ReservTicketsController(TicketRepository ticketRepository, PaymentsRepository paymentRepository, PayPalService payPalService, UserRepository userRepository, SimpMessagingTemplate simpMessagingTemplate){
        this.payPalService = payPalService;
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.simpMessagingTemplate = simpMessagingTemplate;
    }



    
    @GetMapping("/my_booked_tickets")
    public ResponseEntity<?> my_booked_tickets(@RequestParam Long userId){
        List<Payments> payments = paymentRepository.findByUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        Optional<Payments> payment = payments.stream().filter(p -> p.getStatus() == PaymentStatus.BOOKED && p.getExpired_at().isAfter(now)).findFirst();
        if(payment.isPresent()){    
            Payments p = payment.get();
            List<Tickets> tickets = p.getTickets();
            int price = 0;
            for(Tickets t: tickets){
                price += t.getPrice();
            }
            List<Long> ids = p.getTickets().stream().map(Tickets::getId).toList();
            long secondsLeft = java.time.Duration.between(now,p.getExpired_at()).getSeconds();
            Map<String, Object> response = new HashMap<>();
            response.put("ticketsIds", ids);
            response.put("secondsLeft", secondsLeft);
            response.put("price", price);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.ok(Map.of("ticketsIds", new ArrayList<>(), "secondsLeft", 0));
    }



    @PostMapping("/confirm_payment/{userId}")
    public ResponseEntity<?> confirm_payment(@PathVariable Long userId){
        List<Payments> payments = paymentRepository.findByUserId(userId);
        Payments payment = payments.stream().filter(p-> p.getStatus() == PaymentStatus.BOOKED && p.getExpired_at().isAfter(LocalDateTime.now())).findFirst().orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Tickets> tickets = payment.getTickets();
        double price = 0;
        for(Tickets ticket: tickets){
            price+= ticket.getPrice();
        }
        String approvalUrl = payPalService.createOrder(String.valueOf(price), payment.getId());
        return ResponseEntity.ok(Map.of("redirect_url", approvalUrl));
        
        
    }

    @Transactional 
    @PostMapping("/cancel_reserve/{ticket_id}/{user_id}")
    public ResponseEntity<?> deleteticket(@PathVariable String ticket_id, @PathVariable String user_id){
        Long user_long_id = Long.valueOf(user_id.toString());
        Long ticket_long_id = Long.valueOf(ticket_id.toString());
        Tickets ticket = ticketRepository.findById(ticket_long_id).orElseThrow();
        List<Payments> payments = paymentRepository.findByUserId(user_long_id);
        Payments payment = payments.stream().filter(p-> p.getStatus() == PaymentStatus.BOOKED).findFirst().orElseThrow(()-> new RuntimeException("No active booking found"));
        payment.getTickets().remove(ticket);
        if(payment.getTickets().isEmpty()){
            payment.setStatus(PaymentStatus.CANCELLED);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("ticketId", ticket_id);
        data.put("status", "available");
        simpMessagingTemplate.convertAndSend("/topic/session/"+ ticket.getSession().getId(), data);
        paymentRepository.save(payment);
        ticket.setIsAvailable(true);
        ticketRepository.save(ticket);
        return ResponseEntity.ok(Map.of("message", "You have succesfull deleted this ticket"));
    }


    @Transactional
    @PostMapping("/reserve_ticket/{ticket_id}/{user_id}")
    public ResponseEntity<?> reserverticket(@PathVariable String ticket_id, @PathVariable String user_id){
        Long long_id = Long.valueOf(user_id);
        Long ticket_long_id = Long.valueOf(ticket_id);
        
        Users user = userRepository.findById(long_id).orElseThrow();
        Tickets ticket = ticketRepository.findById(ticket_long_id).orElseThrow();

        if(!ticket.getIsAvailable()){
            return ResponseEntity.badRequest().body(Map.of("message", "Билет уже забронирован"));
        }

        List<Payments> activePaymenets = paymentRepository.findByUserId(long_id);
        Payments payment = activePaymenets.stream()
                .filter(p -> p.getStatus() == PaymentStatus.BOOKED && p.getExpired_at().isAfter(LocalDateTime.now()))
                .findFirst()
                .orElse(null);

        if(payment == null){
            payment = new Payments();
            payment.setUser(user);
            payment.setTickets(new ArrayList<>());
            payment = paymentRepository.save(payment);
        }

        if(!payment.getTickets().contains(ticket)){
            payment.getTickets().add(ticket);
            ticket.setIsAvailable(false);
            
            ticketRepository.save(ticket);
            paymentRepository.save(payment); 
            Map<String, Object> data = new HashMap<>();
            data.put("ticketId", ticket.getId());
            data.put("status", "occupied");
            simpMessagingTemplate.convertAndSend("/topic/session/" + ticket.getSession().getId(), data);
            return ResponseEntity.ok(Map.of("message", "Билет добавлен в корзину"));
        }
        
        return ResponseEntity.ok(Map.of("message", "Билет уже в корзине"));
    }

 

    @GetMapping("/cancel")
    public ResponseEntity<?> cancel(@RequestParam("paymentId") Long paymentId){
            Payments payment = paymentRepository.findById(paymentId).orElseThrow();
            payment.setStatus(PaymentStatus.CANCELLED);
            for(Tickets t: payment.getTickets()){
                t.setIsAvailable(true);
                ticketRepository.save(t);   
            }
            paymentRepository.save(payment);
            return ResponseEntity.status(HttpStatus.FOUND).header("Location", "http://localhost:5173/").build();
            
            
        }


    @GetMapping("/success")
    public ResponseEntity<?> success(@RequestParam("token") String token, @RequestParam("paymentId") Long paymentId){
        boolean isCaptured = payPalService.captureOrder(token);
        if(isCaptured){
            Payments payment = paymentRepository.findById(paymentId).orElseThrow();
            payment.setStatus(PaymentStatus.PAID);
            Users user = payment.getUser();
            paymentRepository.save(payment);
            user.getTickets().addAll(payment.getTickets());
            userRepository.save(user);  
            return ResponseEntity.status(HttpStatus.FOUND).header("Location", "http://localhost:5173/payment-success").build();

        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Request failed");
    }

}