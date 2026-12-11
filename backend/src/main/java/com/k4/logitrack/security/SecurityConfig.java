package com.k4.logitrack.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

//Sin token: login, registro y Swagger. Solo ADMIN: auditorias y reportes. Lo demas pide token.
//Los permisos de crear/editar/eliminar van con @PreAuthorize en cada controller.
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity // activa @PreAuthorize
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final SecurityErrorHandler securityErrorHandler;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        //Live Server (VS Code) u otro servidor local en cualquier puerto: localhost / 127.0.0.1
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:*", "http://127.0.0.1:*",
                //Frontend desplegado (Railway, Netlify, Vercel o GitHub Pages)
                "https://*.up.railway.app", "https://*.netlify.app",
                "https://*.vercel.app", "https://*.github.io"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                //Desactivamos CSRF porque la API REST no usa sesiones ni formularios sino JWT
                .csrf(csrf -> csrf.disable())
                //Sin sesiones: cada request debe traer su propio token
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        //Login y registro sin token
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                        //Swagger
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        //CORS (preflight)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        //Pagina de error interna de Spring
                        .requestMatchers("/error").permitAll()
                        //Solo ADMIN
                        .requestMatchers("/auditorias/**", "/reportes/**").hasRole("ADMIN")
                        //Todo lo demas exige estar autenticado
                        .anyRequest().authenticated())
                //Respuestas JSON para 401 y 403
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    //Como JwtFilter es @Component, Spring lo registraria dos veces. Asi solo corre dentro de Security
    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter filter) {
        FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    //Cifrado de contrasenas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Lo usa el login para validar usuario y contrasena contra la BD
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
