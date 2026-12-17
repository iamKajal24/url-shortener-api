package com.kajal.URL.ShortnerAPI.service;

import com.kajal.URL.ShortnerAPI.dto.AuthResponse;
import com.kajal.URL.ShortnerAPI.dto.LoginRequest;
import com.kajal.URL.ShortnerAPI.dto.RegisterRequest;
import com.kajal.URL.ShortnerAPI.entity.User;
import com.kajal.URL.ShortnerAPI.exception.EmailAlreadyExistsException;
import com.kajal.URL.ShortnerAPI.repository.UserRepository;
import com.kajal.URL.ShortnerAPI.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // plain password kabhi save nahi
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        return new AuthResponse(jwtUtil.generateToken(request.getEmail()));
    }
}