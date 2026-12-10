package com.marcofidalgo.awesomenotes.backend.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {
    // This configuration disables CSRF and permits unauthenticated access to the API endpoints via HTTP.

    // CSRF: Cross-Site Request Forgery (CSRF) is a web security exploit that tricks an authenticated user's browser
    // into sending unintended, state-changing requests to a target website.
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests { authorize ->
                authorize
                    .requestMatchers("/api/v1/users/register", "/api/v1/users/login", "/api/v1/notes/**").permitAll() //TODO for development. Should be changed when in PROD
                    .anyRequest().permitAll()
            }
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }
}
