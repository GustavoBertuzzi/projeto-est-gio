package br.com.hst.interniship.security;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import br.com.hst.interniship.service.AuthService;

@Configuration
@EnableWebSecurity
@SecurityScheme(name = SecurityConfig.SECURITY, type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer")
public class SecurityConfig {

    @Autowired
    private SecurityFilter securityFilter;

    @Autowired
    private AuthService authService;

    public static final String SECURITY = "bearerAuth";

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(authService);
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        // Rotas públicas
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/get").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/get/{idAccess}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/person/insert").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/person/update").permitAll()
                        .requestMatchers(HttpMethod.GET, "/person/get").permitAll()
                        .requestMatchers("/material/**").permitAll()
                        .requestMatchers("/*").permitAll()
                        .requestMatchers("/v3/api-docs.yaml", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()                        .requestMatchers(HttpMethod.POST, "/material/insert").permitAll()
                        .requestMatchers(HttpMethod.POST, "/access/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/access/login").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/material/update").permitAll()
                        .requestMatchers(HttpMethod.GET, "/material/get").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/material/delete").permitAll()
                        .requestMatchers(HttpMethod.POST, "/study/launch").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/study/delete/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/study/get").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api").permitAll() // do outro código
                        // Qualquer outra rota precisa estar autenticada
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
