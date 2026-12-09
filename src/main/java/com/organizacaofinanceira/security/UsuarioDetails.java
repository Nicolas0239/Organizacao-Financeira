package com.organizacaofinanceira.security;

import com.organizacaofinanceira.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Adapta nossa entidade Usuario para o Spring Security (o "principal" autenticado). */
public class UsuarioDetails implements UserDetails {
    private final Long id;
    private final String email;
    private final String senhaHash;

    public UsuarioDetails(Usuario u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.senhaHash = u.getSenhaHash();
    }

    public Long getId() { return id; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }
    @Override public String getPassword() { return senhaHash; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
