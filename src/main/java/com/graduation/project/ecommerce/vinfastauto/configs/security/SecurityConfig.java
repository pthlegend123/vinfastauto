package com.graduation.project.ecommerce.vinfastauto.configs.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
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
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthFilter jwtAuthFilter;

        private static final String[] PUBLIC_URLS = {
                        "/.well-known/jwks.json",
                        "/auth/customer/**",                      // Kênh public: đăng ký & đăng nhập khách hàng
                        "/internal/auth/login",                     // Kênh internal: nhân viên/manager đăng nhập
                        "/internal/auth/forgot-password/send-otp",
                        "/internal/auth/forgot-password/verify-otp",
                        "/internal/auth/forgot-password/reset",
                        "/otp/**",                                 // Luồng đăng ký OTP 3 bước
                        "/products/**",
                        "/chatbot/**",
                        "/swagger-ui/**",
                        "/api-docs/**",
                        "/actuator/**",
                        "/telegram/**",
                        "/vnpay/webhook"
        };

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(AbstractHttpConfigurer::disable)
                                .cors(Customizer.withDefaults())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> {
                                        for (String url : PUBLIC_URLS) {
                                                auth.requestMatchers(
                                                                org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher
                                                                                .withDefaults().matcher(url))
                                                                .permitAll();
                                        }
                                        auth.anyRequest().authenticated();
                                })
                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}
