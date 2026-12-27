package com.exemple.gestionstages.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/style.css", "/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/etudiants", "/enseignants", "/entreprises", "/stages")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/stages/*/supprimer").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/stages/*/validation")
                        .hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.POST, "/reunions", "/reunions/*/supprimer")
                        .hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.POST, "/etudiants/*/avancement")
                        .hasAnyRole("ADMIN", "STUDENT")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .httpBasic(basic -> {})
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService() {
        var admin = User.withUsername("admin")
                .password("{noop}admin123")
                .roles("ADMIN")
                .build();
        var teacher = User.withUsername("enseignant")
                .password("{noop}enseignant123")
                .roles("TEACHER")
                .build();
        var student = User.withUsername("etudiant")
                .password("{noop}etudiant123")
                .roles("STUDENT")
                .build();
        return new InMemoryUserDetailsManager(admin, teacher, student);
    }
}
