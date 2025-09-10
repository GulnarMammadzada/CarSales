package com.example.carsales.service;

import com.example.carsales.dto.AuthenticationRequest;
import com.example.carsales.dto.AuthenticationResponse;
import com.example.carsales.dto.OwnerCreateDTO;

public interface AuthService {
    AuthenticationResponse authenticate(AuthenticationRequest request);
    String register(OwnerCreateDTO request);
}