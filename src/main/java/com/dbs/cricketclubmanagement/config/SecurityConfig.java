
package com.dbs.cricketclubmanagement.config;

import com.dbs.cricketclubmanagement.entity.AppUser;
import com.dbs.cricketclubmanagement.repository.AppUserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    // Encrypt passwords using BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Redirect users to the correct dashboard after login
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {

        return (request, response, authentication) -> {

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            boolean isCoach = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_COACH"));

            if (isAdmin) {
                response.sendRedirect("/admin/dashboard");
            } else if (isCoach) {
                response.sendRedirect("/coach/dashboard");
            } else {
                response.sendRedirect("/player/dashboard");
            }
        };
    }

    // Configure application security
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler successHandler)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public pages accessible without login
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/registration-success",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/access-denied"
                        ).permitAll()

                        // Admin-only pages
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        // Coach dashboard and management
                        .requestMatchers("/coach/**")
                        .hasAnyRole("ADMIN", "COACH")

                        // Player personal dashboard
                        .requestMatchers("/player/**")
                        .hasRole("PLAYER")

                        // Cricket management: Admin and Coach
                        .requestMatchers(
                                "/players/**",
                                "/teams/**",
                                "/matches/**",
                                "/performances/**",
                                "/statistics/**"
                        ).hasAnyRole("ADMIN", "COACH")

                        // All remaining pages require authentication
                        .anyRequest().authenticated()
                )

                // Login configuration
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(successHandler)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Logout configuration
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                // Access denied handling
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    // Automatically create demonstration accounts
    @Bean
    public CommandLineRunner createDemoUsers(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            createUser(
                    repository, passwordEncoder,
                    "admin",
                    "admin@dbscrickethub.com",
                    "Admin@123",
                    "ADMIN"
            );

            createUser(
                    repository, passwordEncoder,
                    "coach",
                    "coach@dbscrickethub.com",
                    "Coach@123",
                    "COACH"
            );

            createUser(
                    repository, passwordEncoder,
                    "player",
                    "player@dbscrickethub.com",
                    "Player@123",
                    "PLAYER"
            );
        };
    }

    // Helper method to create demo users
    private void createUser(
            AppUserRepository repository,
            PasswordEncoder encoder,
            String username,
            String email,
            String password,
            String role) {

        if (!repository.existsByUsername(username)) {

            AppUser user = new AppUser();

            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(encoder.encode(password));
            user.setRole(role);

            repository.save(user);
        }
    }
}
