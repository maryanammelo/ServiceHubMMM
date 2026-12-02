package com.servicehub.servicehub_api.security;

import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService users;
    private final com.servicehub.servicehub_api.v1.HubUserRepository hubUsers;
    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService users, com.servicehub.servicehub_api.v1.HubUserRepository hubUsers) { this.jwtService = jwtService; this.users = users; this.hubUsers=hubUsers; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        var currentAuthentication = SecurityContextHolder.getContext().getAuthentication();
        if (header != null && header.startsWith("Bearer ")
                && (currentAuthentication == null || currentAuthentication instanceof AnonymousAuthenticationToken)) {
            try {
                var claims = jwtService.claims(header.substring(7));
                String email = claims.getSubject();
                org.springframework.security.core.userdetails.UserDetails details;
                if("v1".equals(claims.get("apiVersion",String.class))) {
                    var u=hubUsers.findByEmailIgnoreCase(email).filter(user -> user.active)
                        .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Usuário inativo"));
                    if(!u.id.equals(claims.get("uid",Long.class))) throw new IllegalArgumentException("Identidade inválida");
                    details=new com.servicehub.servicehub_api.v1.HubPrincipal(u.id,u.email,u.role.name());
                } else {
                    if(request.getRequestURI().startsWith("/api/v1/")) throw new IllegalArgumentException("Token da API anterior");
                    details=users.loadUserByUsername(email);
                }
                var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException | org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
                SecurityContextHolder.clearContext();
                SecurityError.write(request, response, 401, "Token inválido ou expirado");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
