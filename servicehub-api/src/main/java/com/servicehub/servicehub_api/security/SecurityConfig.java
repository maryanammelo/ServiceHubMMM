package com.servicehub.servicehub_api.security;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.web.cors.*;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder() {return new BCryptPasswordEncoder();}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {return config.getAuthenticationManager();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http,JwtAuthenticationFilter jwt) throws Exception {
  return http.csrf(c->c.disable()).cors(c->{})
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(auth->auth
    .requestMatchers(HttpMethod.OPTIONS,"/**").permitAll()
    .requestMatchers(HttpMethod.POST,"/api/auth/login","/api/auth/register","/graphql","/api/v1/auth/register","/api/v1/auth/login").permitAll()
    .requestMatchers("/docs","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/api-docs/**","/actuator/health","/actuator/health/**","/actuator/info").permitAll()
    .requestMatchers("/actuator/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.GET,"/api/servicos/**","/api/v1/info","/api/v1/services","/api/v1/services/*","/api/v1/services/*/reviews","/api/v1/reviews/*").permitAll()
    .anyRequest().authenticated())
   .exceptionHandling(ex->ex.authenticationEntryPoint((r,s,e)->SecurityError.write(r,s,401,"Não autenticado"))
    .accessDeniedHandler((r,s,e)->SecurityError.write(r,s,403,"Acesso negado")))
   .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${servicehub.cors.origins:http://localhost:5173}") String origins) {
  var config=new CorsConfiguration();var allowed=Arrays.stream(origins.split(",")).map(String::strip).filter(s->!s.isBlank()).toList();
  if(allowed.stream().anyMatch(s->s.contains("*")))throw new IllegalArgumentException("Configure origens CORS explícitas.");
  config.setAllowedOrigins(allowed);config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
  config.setAllowedHeaders(List.of("Authorization","Content-Type","X-Request-Id"));config.setExposedHeaders(List.of("Location","X-Request-Id"));
  var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",config);return source;
 }
}
