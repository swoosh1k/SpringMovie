package com.example.application_tickets.model;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class Users {
    private String username; 
    private String password; 
    private String email;
    private Double account_money; 
    private Integer account_points;

   
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @OneToMany
    @JoinColumn(name = "ticket_id")
    private List<Tickets> tickets; 


   

    public Users(String username, String password, String email, Double account_money, List<Tickets> tickets, Integer account_points){
        this.tickets = tickets;
        this.account_points = account_points;
        this.account_money = account_money; 
        this.username = username;
        this.password = password;
        this.email = email;
    }


     public Users(){

    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public void setUsername(String username){this.username = username;}
    public void setEmail(String email){this.email = email;}
    public void setPassword(String password){this.password = password;}
      public double getAccount_money() {
        return account_money;
    }

    public void setAccount_money(Double account_money) {
        this.account_money = account_money;
    }
    
    public List<Tickets> getTickets() {
        return tickets;
    }

    public void setTickets(List<Tickets> tickets) {
        this.tickets = tickets;
    }



     public long getAccount_points() {
        return account_points;
    }

    public void setAccount_points(int account_points) {
        this.account_points = account_points;
    }
    
    public String getUsername(){return username;}
    public String getEmail(){return email;}
    public String getPassword(){return password;}



}
