package com.servicehub.servicehub_api.v1;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import java.util.*;
public record HubPrincipal(Long id,String email,String role) implements UserDetails {
 public String getUsername() { return email; }
 public String getPassword() { return ""; }
 public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_"+role)); }
}
