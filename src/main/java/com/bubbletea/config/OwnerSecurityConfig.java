package com.bubbletea.config;

import com.bubbletea.exception.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableWebSecurity
public class OwnerSecurityConfig {

    @Bean
    SecurityFilterChain reportSecurity(HttpSecurity http, JsonMapper json) throws Exception {
        AuthenticationEntryPoint signInRequired = (request, response, error) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            if (!"XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Bubble Tea Reports\", charset=\"UTF-8\"");
            }
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            json.writeValue(response.getOutputStream(),
                    new ApiError(401, "OWNER_AUTH_REQUIRED", "Sign in as the owner to view the report"));
        };

        return http.securityMatcher("/api/report")
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().hasRole("OWNER"))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(signInRequired))
                .httpBasic(basic -> basic.authenticationEntryPoint(signInRequired))
                .build();
    }

    @Bean
    Pbkdf2PasswordEncoder ownerPasswordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    InMemoryUserDetailsManager ownerUsers(
            @Value("${BUBBLETEA_OWNER_PASSWORD:}") String password,
            Pbkdf2PasswordEncoder encoder) {
        InMemoryUserDetailsManager users = new InMemoryUserDetailsManager();
        if (!password.isBlank()) {
            users.createUser(User.withUsername("owner")
                    .password(encoder.encode(password))
                    .roles("OWNER")
                    .build());
        }
        return users;
    }
}
