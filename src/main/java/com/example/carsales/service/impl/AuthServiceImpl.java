package com.example.carsales.service.impl;

import com.example.carsales.dto.AuthenticationRequest;
import com.example.carsales.dto.AuthenticationResponse;
import com.example.carsales.dto.OwnerCreateDTO;
import com.example.carsales.entity.Owner;
import com.example.carsales.exception.ResourceNotFoundException;
import com.example.carsales.repository.OwnerRepository;
import com.example.carsales.service.AuthService;
import com.example.carsales.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Owner owner = ownerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        var jwtToken = jwtUtil.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(owner.getUsername())
                        .password(owner.getPassword())
                        .authorities(new java.util.ArrayList<>())
                        .build()
        );

        return new AuthenticationResponse(
                jwtToken,
                owner.getId(),
                owner.getUsername(),
                owner.getEmail(),
                owner.getFirstName(),
                owner.getLastName()
        );
    }

    @Override
    public String register(OwnerCreateDTO request) {
        if (ownerRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (ownerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Owner owner = new Owner();
        owner.setFirstName(request.getFirstName());
        owner.setLastName(request.getLastName());
        owner.setEmail(request.getEmail());
        owner.setPhoneNumber(request.getPhoneNumber());
        owner.setUsername(request.getUsername());
        owner.setPassword(passwordEncoder.encode(request.getPassword()));
        owner.setAddress(request.getAddress());

        ownerRepository.save(owner);

        return "User registered successfully. Please login to get access token.";
    }
}