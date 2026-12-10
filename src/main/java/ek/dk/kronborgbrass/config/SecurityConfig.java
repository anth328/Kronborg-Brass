package ek.dk.kronborgbrass.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/concerts").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/concerts").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/concerts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/concerts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/media").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/media/**").hasRole("ADMIN")
                        .requestMatchers("/api/concerts/rehearsals/**").authenticated()
                        .requestMatchers("/user/**").authenticated()
                        .requestMatchers("/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/texts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/texts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/texts/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK))
                        .failureHandler((request, response, exception) ->
                                sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Forkert brugernavn eller adgangskode")))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK)))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Du skal være logget ind"))
                        .accessDeniedHandler((request, response, exception) ->
                                sendError(response, HttpServletResponse.SC_FORBIDDEN,
                                        "Kun administratorer har adgang")));

        return http.build();
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"detail\":\"" + message + "\"}");
    }
}