package com.example.carsales.service.impl;

import com.example.carsales.entity.Owner;
import com.example.carsales.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final OwnerRepository ownerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Owner owner = ownerRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();

        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        if (isAdmin(owner)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        return User.builder()
                .username(owner.getUsername())
                .password(owner.getPassword())
                .authorities(authorities) // İndi authorities var!
                .build();
    }


    private boolean isAdmin(Owner owner) {
        if ("admin".equals(owner.getUsername())) {
            return true;
        }

        if (owner.getEmail().startsWith("admin@")) {
            return true;
        }

        if (owner.getId() != null && owner.getId() == 1L) {
            return true;
        }

        return false;
    }
}