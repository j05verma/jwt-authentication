package com.example.jwt.config;

import com.example.jwt.common.Role;
import com.example.jwt.security.JwtAccessDeniedHandler;
import com.example.jwt.security.JwtAuthenticationEntryPoint;
import com.example.jwt.security.JwtAuthenticationFilter;
import com.example.jwt.security.JwtAuthenticationManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    // Manager responsible for JWT authentication
    private final JwtAuthenticationManager jwtAuthenticationManager;

    // Handler responsible for unauthorized requests
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    // Handler responsible for forbidden requests
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    // Configure application security
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        // Create custom JWT authentication filter
        JwtAuthenticationFilter jwtAuthenticationFilter
                = new JwtAuthenticationFilter(
                        jwtAuthenticationManager,
                        jwtAuthenticationEntryPoint
        );
        http
              // Disable CSRF for Bearer token authentication
                .csrf(AbstractHttpConfigurer::disable)

                // Disable default form login
                .formLogin(AbstractHttpConfigurer::disable)

                // Disable HTTP Basic authentication
                .httpBasic(AbstractHttpConfigurer::disable)

                // Disable default session-based logout
                .logout(AbstractHttpConfigurer::disable)

                // Configure stateless authentication
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Configure unauthorized request handler
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                )

                // Configure API access permissions
                .authorizeHttpRequests( auth -> auth

                        // Allow public APIs without authentication
                        .requestMatchers("/public/api/**")
                        .permitAll()

                        // Allow only admin users
                        .requestMatchers("/private/api/admin/**")
                        .hasAuthority(Role.ROLE_ADMIN.name())

                        // Allow normal and admin users
                        .requestMatchers("/private/api/**")
                        .hasAnyAuthority(
                                Role.ROLE_USER.name(),
                                Role.ROLE_ADMIN.name()
                        )

                        // Deny all other requests
                        .anyRequest()
                        .denyAll()
                )
                // Register custom JWT authentication filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );
        // Build and return security filter chain
        return http.build();
    }

    // Create password encoder for hashing and verification
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
