package com.tomato.config;

import com.tomato.security.CustomUserDetailsService;
import com.tomato.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.AuthenticationEntryPoint;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "Unauthorized"
                                )
                        )
                )

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        // Owner-specific restaurant listing
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/restaurants/my"
                        ).hasRole("RESTAURANT")

                        // Owner-specific menu management listing
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/restaurants/*/menu/manage"
                        ).hasRole("RESTAURANT")

                                // Restaurant order management
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/restaurants/*/orders"
                                ).hasRole("RESTAURANT")

// Customer order history
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/orders/my",
                                        "/api/orders/*"
                                ).hasRole("CUSTOMER")

// Place orders
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/orders"
                                ).hasRole("CUSTOMER")

// Cancel orders
                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/orders/*/cancel"
                                ).hasRole("CUSTOMER")

// Update restaurant order status
                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/orders/*/status"
                                ).hasRole("RESTAURANT")

                        // Public restaurant discovery
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/restaurants",
                                "/api/restaurants/**"
                        ).permitAll()

                        // Public menu discovery
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/restaurants/*/menu",
                                "/api/restaurants/*/menu/**"
                        ).permitAll()

                        // Restaurant creation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/restaurants"
                        ).hasRole("RESTAURANT")

                        // Restaurant updates
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/restaurants/**"
                        ).hasRole("RESTAURANT")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/restaurants/**"
                        ).hasRole("RESTAURANT")

                        // Menu item creation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/restaurants/*/menu"
                        ).hasRole("RESTAURANT")

                        // Menu item updates
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/menu-items/**"
                        ).hasRole("RESTAURANT")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/menu-items/**"
                        ).hasRole("RESTAURANT")

                        // Menu item deletion
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/menu-items/**"
                        ).hasRole("RESTAURANT")

                        // Admin operations
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                                .requestMatchers(
                                        "/actuator/health",
                                        "/error",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/v3/api-docs/**"
                                ).permitAll()

                                // Public homepage
                                .requestMatchers(HttpMethod.GET, "/").permitAll()

                                .requestMatchers("/api/riders/**").hasRole("RIDER")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}