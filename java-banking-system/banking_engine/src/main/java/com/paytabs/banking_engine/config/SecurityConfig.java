package com.paytabs.banking_engine.config;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return PasswordEncoderFactories
                                .createDelegatingPasswordEncoder();
        }

        @Bean
        public UserDetailsService userDetailsService(
                        PasswordEncoder encoder) {

                return new InMemoryUserDetailsManager(
                                User.withUsername("admin")
                                                .password(encoder.encode("Admin@123"))
                                                .roles("ADMIN")
                                                .build(),

                                User.withUsername("customer1")
                                                .password(encoder.encode("Customer1@123"))
                                                .roles("CUSTOMER")
                                                .build(),

                                User.withUsername("customer2")
                                                .password(encoder.encode("Customer2@123"))
                                                .roles("CUSTOMER")
                                                .build(),

                                User.withUsername("router-service")
                                                .password(encoder.encode("Router@123"))
                                                .roles("SERVICE")
                                                .build()

                );
        }

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http) throws Exception {

                http
                                .csrf(csrf -> csrf.disable())

                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(
                                                                org.springframework.http.HttpMethod.POST,
                                                                "/process",
                                                                "/internal/transaction-declines")
                                                .hasRole("SERVICE")

                                                .requestMatchers("/api/transactions/**")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/customer/**")
                                                .hasRole("CUSTOMER")
                                                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                                                .anyRequest().authenticated())
                                .httpBasic(basic -> basic
                                                .authenticationEntryPoint(
                                                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

                return http.build();
        }
}
