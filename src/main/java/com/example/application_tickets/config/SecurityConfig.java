    package com.example.application_tickets.config;

    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.web.SecurityFilterChain;

    @Configuration
    @EnableWebSecurity
    public class SecurityConfig {

        @Bean
        public BCryptPasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

       @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                .cors(cors -> cors.configurationSource(request -> {
                    var opt = new org.springframework.web.cors.CorsConfiguration();
                    opt.setAllowedOrigins(java.util.List.of("http://localhost:5173"));
                    opt.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    opt.setAllowedHeaders(java.util.List.of("*"));
                    opt.setAllowCredentials(true);
                    return opt;
                }))
                // 1. Отключаем CSRF (обязательно для POST запросов извне)
                .csrf(csrf -> csrf.disable())
                
                // 2. Устанавливаем безсессионный режим (Stateless), так как у нас JWT
                .sessionManagement(session -> session
                    .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)
                )
                
                .authorizeHttpRequests(auth -> auth
                    // 3. Разрешаем всё для отладки, пока не подключен JwtFilter
                    .requestMatchers("/api/**").permitAll() 
                    .anyRequest().authenticated()
                )
                
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

            return http.build();
        }
    }