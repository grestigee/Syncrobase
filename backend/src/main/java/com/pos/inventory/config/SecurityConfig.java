package com.pos.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disabled for stateless REST APIs, ensure other mechanisms if using session
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Whitelist Authentication paths and static SPA assets
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/system/backup/**").permitAll()
                .requestMatchers("/api/admin/**").permitAll()
                .requestMatchers("/", "/index.html", "/assets/**", "/favicon.ico").permitAll()
                .requestMatchers("/login", "/dashboard", "/reports", "/settings").permitAll()
                
                // Developer Mode (Swagger UI) disembunyikan dan dikunci hanya untuk Super Admin
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/swagger-resources/**").hasRole("SUPER_ADMIN")

                // External Suppliers can only view/update Purchase Orders assigned to them
                .requestMatchers(HttpMethod.GET, "/api/purchase-orders/**").hasAnyRole("SUPER_ADMIN", "EXTERNAL_SUPPLIER")
                .requestMatchers(HttpMethod.PUT, "/api/purchase-orders/**").hasAnyRole("SUPER_ADMIN", "EXTERNAL_SUPPLIER")
                
                // Super Admin has full read/write access to POS, Inventory, etc.
                .requestMatchers("/api/pos/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/inventory/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/products/**").permitAll()
                .requestMatchers("/api/sales/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                
                // Require auth for everything else
                .anyRequest().authenticated()
            );
            
        return http.build();
    }
}
