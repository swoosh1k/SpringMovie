package com.example.application_tickets.controller;
import com.example.application_tickets.model.Users;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;
import com.example.application_tickets.respository.UserRepository;
import com.example.application_tickets.security.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")

public class UserController{
    
    private final UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;


    public UserController(UserRepository userRepository, JwtUtils jwtUtils, BCryptPasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils; 
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> data){
        String email = data.get("email").toString();
        String password = data.get("password").toString();
        String username = data.get("username").toString();
        if(userRepository.existsByEmail(email)){
            Map<String, String> badResponse = new HashMap<>();
            badResponse.put("status", "error");
            badResponse.put("message","This account is already exists!");
            return ResponseEntity.badRequest().body(badResponse);

        }
        String encodedpassword = passwordEncoder.encode(password);
        Users new_user = new Users(username, encodedpassword,email, 100.0, null, 150);
        Users created_user = userRepository.save(new_user);
        Map<String, Object> success_map = new HashMap<>();
        success_map.put("status", "200");
        success_map.put("user", created_user);
        return ResponseEntity.ok(success_map);

    } 



    @PostMapping("/login")
    public ResponseEntity<?>  userLogin(@RequestBody Map<String, String> data){
        String email = data.get("email");
        String password = data.get("password");
        Users user = userRepository.findByEmail(email);
        if(user != null){
            if(passwordEncoder.matches(password, user.getPassword())){
                Map<String, String> response = new HashMap<>();
                String token = jwtUtils.generateToken(user);
                response.put("status", "sucess");
                response.put("token", token);
                response.put("message", "welcome");
                return ResponseEntity.ok(response);


            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Uncorrect username or password");
    }


}