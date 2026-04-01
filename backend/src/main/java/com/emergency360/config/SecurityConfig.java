package com.emergency360.config;

import com.emergency360.entity.User;
import com.emergency360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;

    // ✅ Password Encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ Load user from DB using email
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "No user found with email: " + email));

            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            );
        };
    }

    // ✅ Security Configuration
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF
            .csrf(AbstractHttpConfigurer::disable)

            // Stateless session
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                // Public APIs
                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()

                // Dashboard
                .requestMatchers(HttpMethod.GET, "/incidents/dashboard")
                    .hasAnyRole("RESPONDER", "ADMIN")

                // Daily Summary
                .requestMatchers(HttpMethod.GET, "/incidents/daily-summary")
                    .hasRole("ADMIN")

                // Assign Incident
                .requestMatchers(HttpMethod.PUT, "/incidents/*/assign")
                    .hasRole("ADMIN")

                // Update Status
                .requestMatchers(HttpMethod.PUT, "/incidents/*/status")
                    .hasAnyRole("RESPONDER", "ADMIN")

                // Create + Get Incidents
                .requestMatchers(HttpMethod.POST, "/incidents")
                    .hasAnyRole("USER", "RESPONDER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/incidents")
                    .hasAnyRole("USER", "RESPONDER", "ADMIN")

                // Panic Button
                .requestMatchers(HttpMethod.POST, "/panic")
                    .hasAnyRole("USER", "RESPONDER", "ADMIN")

                // All others need authentication
                .anyRequest().authenticated()
            )

            // ✅ IMPORTANT: Enable Basic Auth (fixes 403)
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}