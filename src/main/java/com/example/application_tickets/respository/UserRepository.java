package com.example.application_tickets.respository;
import com.example.application_tickets.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<Users,Long>{
    boolean existsByEmail(String email);
    Users findByUsername(String username);
    Users findByEmail(String email);
}