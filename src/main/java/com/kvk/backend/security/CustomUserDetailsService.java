package com.kvk.backend.security;

import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Загрузка пользователя из БД для Spring Security.
 * Поддержка soft delete через isDeleted → isEnabled().
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return buildUserDetailsForLogin(user); // principal = email, so DaoAuthenticationProvider is happy
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));

        return buildUserDetails(user);
    }

    private UserDetails buildUserDetails(User user) {
        return buildUserDetailsWithPrincipal(user, user.getId().toString());
    }

    private UserDetails buildUserDetailsForLogin(User user) {
        return buildUserDetailsWithPrincipal(user, user.getEmail());
    }

    private UserDetails buildUserDetailsWithPrincipal(User user, String principal) {
        List<SimpleGrantedAuthority> authorities;

        if (user.getUserRole() != null) {
            authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + user.getUserRole().getRole().name()));
        } else {
            authorities = Collections.emptyList();
        }

        boolean isEnabled = !Boolean.TRUE.equals(user.getIsDeleted());

        return new org.springframework.security.core.userdetails.User(
                principal,
                user.getPassword(),
                isEnabled, // enabled
                true, // accountNonExpired
                true, // credentialsNonExpired
                isEnabled, // accountNonLocked
                authorities);
    }
}
