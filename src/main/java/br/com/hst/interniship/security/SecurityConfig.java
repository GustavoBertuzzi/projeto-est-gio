package br.com.hst.interniship.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    SecurityFilter securityFilter;

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .build();
    }  
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
    	System.out.println("-------------------------------------------------------------------- teste");
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/person/insert").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/person/update").permitAll()
                        .requestMatchers(HttpMethod.GET, "/person/get").permitAll()
                        .requestMatchers(HttpMethod.POST, "/material/insert").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/material/update").permitAll()
                        .requestMatchers(HttpMethod.GET, "/material/get").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/material/delete").permitAll()
                        .requestMatchers(HttpMethod.POST, "/study/launch").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/study/delete").permitAll()
                        .requestMatchers(HttpMethod.GET, "/study/get").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}