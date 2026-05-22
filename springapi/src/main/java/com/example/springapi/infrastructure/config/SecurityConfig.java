package com.example.springapi.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        // ═══════════════════════════════════════════
                        //  PUBLIC — Anonim kullanıcılar erişebilir
                        // ═══════════════════════════════════════════

                        // Blog: Herkes blogları görebilir
                        .requestMatchers(HttpMethod.GET, "/api/blogs").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/slug/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/categories").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/enums").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/{id}").permitAll()

                        // Review: Herkes reviewları görebilir, yeni review gönderebilir
                        .requestMatchers(HttpMethod.GET, "/api/reviews").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/reviews/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/reviews/stats").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reviews").permitAll()

                        // Contact: Herkes iletişim formu gönderebilir
                        .requestMatchers(HttpMethod.POST, "/api/contacts").permitAll()

                        // ═══════════════════════════════════════════
                        //  ADMIN — Sadece "admin" rolü (Keycloak realm role)
                        // ═══════════════════════════════════════════

                        // Blog: Create, Update, Delete
                        .requestMatchers(HttpMethod.POST, "/api/blogs").hasRole("admin")
                        .requestMatchers(HttpMethod.PUT, "/api/blogs/**").hasRole("admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/blogs/**").hasRole("admin")

                        // Review: Approve, Reject, Delete
                        .requestMatchers(HttpMethod.PATCH, "/api/reviews/**").hasRole("admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").hasRole("admin")

                        // Contact: Mesajları okuma, silme, stats
                        .requestMatchers(HttpMethod.GET, "/api/contacts").hasRole("admin")
                        .requestMatchers(HttpMethod.GET, "/api/contacts/{id}").hasRole("admin")
                        .requestMatchers(HttpMethod.GET, "/api/contacts/stats").hasRole("admin")
                        .requestMatchers(HttpMethod.PATCH, "/api/contacts/**").hasRole("admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/contacts/**").hasRole("admin")

                        // Rebuild & Admin panel
                        .requestMatchers("/api/admin/**").hasRole("admin")

                        // Geri kalan her şey
                        .anyRequest().authenticated()
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                // Keycloak JWT'de roller "realm_access.roles" altında gelir
                                // Spring Security bunu "ROLE_admin" şeklinde map eder
                                .jwtAuthenticationConverter(new KeycloakJwtAuthenticationConverter())
                        )
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4321"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
