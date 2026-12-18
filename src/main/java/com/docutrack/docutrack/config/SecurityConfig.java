package com.docutrack.docutrack.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import com.docutrack.docutrack.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Tells Spring Security how to find a user when they log in.
    // Both the email and the password are matched exactly as typed (case-sensitive).
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return email -> {
            com.docutrack.docutrack.model.User user = userRepository.findByEmail(email.trim())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    .build();
        };
    }

    // Who can open which pages
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/staff/login", "/register", "/error", "/css/**", "/js/**").permitAll()
                .requestMatchers("/h2-console/**").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/registrar/**").hasRole("REGISTRAR")
                .requestMatchers("/student/**").hasAnyRole("STUDENT", "ALUMNI")
                .requestMatchers("/reports/**").hasAnyRole("ADMIN", "REGISTRAR")
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            // Logged-out visitors of staff pages go to the staff login, everyone else to the student login
            .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                String path = request.getRequestURI().substring(request.getContextPath().length());
                boolean staffArea = path.startsWith("/admin") || path.startsWith("/registrar")
                        || path.startsWith("/reports") || path.startsWith("/h2-console");
                response.sendRedirect(request.getContextPath() + (staffArea ? "/staff/login" : "/login"));
            }))
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(this::onLoginSuccess)
                .failureHandler(this::onLoginFailure)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessHandler(this::onLogoutSuccess)
                .permitAll()
            );
        return http.build();
    }

    // Staff accounts may only sign in on the staff page, students and alumni only on the student page
    private void onLoginSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException {
        boolean staffAccount = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_REGISTRAR"));
        boolean staffPortal = "staff".equals(request.getParameter("portal"));

        if (staffAccount != staffPortal) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect(request.getContextPath() + (staffPortal ? "/staff/login?wrong" : "/login?wrong"));
            return;
        }
        response.sendRedirect(request.getContextPath() + "/");
    }

    private void onLoginFailure(HttpServletRequest request, HttpServletResponse response,
                                AuthenticationException exception) throws IOException {
        boolean staffPortal = "staff".equals(request.getParameter("portal"));
        response.sendRedirect(request.getContextPath() + (staffPortal ? "/staff/login?error" : "/login?error"));
    }

    private void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                 Authentication authentication) throws IOException {
        boolean staffPortal = "staff".equals(request.getParameter("portal"));
        response.sendRedirect(request.getContextPath() + (staffPortal ? "/staff/login?logout" : "/login?logout"));
    }
}