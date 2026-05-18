package com.example.session12.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.session12.exception.DuplicateResourceException;
import com.example.session12.model.dto.LoginRequest;
import com.example.session12.model.dto.RegisterRequest;
import com.example.session12.model.dto.TokenResponse;
import com.example.session12.model.entity.User;
import com.example.session12.repository.UserRepository;
import com.example.session12.security.JwtProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is duplicated");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");
        userRepository.save(user);
    }

    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        String accessToken = jwtProvider.generateAccessToken(authentication.getName());
        String refreshToken = jwtProvider.generateRefreshToken(authentication.getName());

        return new TokenResponse(accessToken, refreshToken, "Bearer");
    }
}
