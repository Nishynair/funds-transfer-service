package com.example.funds_transfer_service.service;

import com.example.funds_transfer_service.dto.AuthRequest;
import com.example.funds_transfer_service.dto.AuthResponse;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.exception.UnauthorizedException;
import com.example.funds_transfer_service.repository.UserRepository;
import com.example.funds_transfer_service.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtTokenProvider;

    public AuthResponse login(AuthRequest request) {
        log.info("Login attempt for username='{}'", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        log.info("Password match for '{}'? {}", request.getUsername(), matches);

        if (!matches) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        return new AuthResponse(token);
    }
}
