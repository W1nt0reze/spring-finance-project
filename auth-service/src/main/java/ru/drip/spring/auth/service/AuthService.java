package ru.drip.spring.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.drip.spring.auth.domain.User;
import ru.drip.spring.auth.dto.AuthResponse;
import ru.drip.spring.auth.dto.LoginRequest;
import ru.drip.spring.auth.dto.RegisterRequest;
import ru.drip.spring.auth.dto.UserResponse;
import ru.drip.spring.auth.error.ConflictException;
import ru.drip.spring.auth.error.NotFoundException;
import ru.drip.spring.auth.repository.UserRepository;
import ru.drip.spring.auth.security.JwtService;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User with this email already exists");
        }
        User saved = userRepository.save(newUser(request));
        return tokenResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        return tokenResponse(findByEmail(request.email()));
    }

    public UserResponse me(String email) {
        return toResponse(findByEmail(email));
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private User newUser(RegisterRequest request) {
        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        return user;
    }

    private AuthResponse tokenResponse(User user) {
        return new AuthResponse(jwtService.generate(user), toResponse(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
                user.getRole(), user.getCreatedAt());
    }
}
