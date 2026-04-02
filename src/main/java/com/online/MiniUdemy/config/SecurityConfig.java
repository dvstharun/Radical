package com.online.MiniUdemy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAuthenticationSuccessHandler successHandler;

    public SecurityConfig(CustomAuthenticationSuccessHandler successHandler) {
        this.successHandler = successHandler;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                    // 1. Allow public access to home, auth pages, and static assets
                    .requestMatchers("/", "/home", "/register", "/login", "/css/**", "/js/**", "/access-denied", "/uploads/**").permitAll()
                    
                    // 2. FIXED: Use hasAuthority for strict, exact-string matching
                    .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                    .requestMatchers("/instructor/**").hasAuthority("ROLE_INSTRUCTOR")
                    .requestMatchers("/student/**").hasAuthority("ROLE_STUDENT")
                    
                    // 3. Profile editing requires the user to be logged in (any role)
                    
                    .anyRequest().authenticated()
            )
            .formLogin(form -> form
                    .loginPage("/login")
                    .successHandler(successHandler) 
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout=true")
                    .permitAll()
            )
            // 4. ADDED: Tell Spring where to send unauthorized users
            .exceptionHandling(exception -> exception
                    .accessDeniedPage("/access-denied")
            );

        return http.build();
    }
}