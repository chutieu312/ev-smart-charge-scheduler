package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.User;
import com.chargescape.scheduler.dto.AuthDto;
import com.chargescape.scheduler.repository.UserRepository;
import com.chargescape.scheduler.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        var user = User.builder()
                .username(req.username())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .build();
        user = userRepository.save(user);
        var userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        return new AuthDto.AuthResponse(jwtUtils.generateToken(userDetails), user.getUsername(), user.getId());
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        var userDetails = userDetailsService.loadUserByUsername(req.username());
        var user = userRepository.findByUsername(req.username()).orElseThrow();
        return new AuthDto.AuthResponse(jwtUtils.generateToken(userDetails), user.getUsername(), user.getId());
    }
}
