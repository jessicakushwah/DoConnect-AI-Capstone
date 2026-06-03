package com.doconnect.service;


import com.doconnect.dto.AuthDtos;
import com.doconnect.exception.ApiException;
import com.doconnect.entity.User;
import com.doconnect.repository.UserRepository;
import com.doconnect.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager auth;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt, AuthenticationManager auth) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.auth = auth;
    }

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new ApiException("Email already registered");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(encoder.encode(request.password()));
        users.save(user);
        return response(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = users.findByEmail(request.email()).orElseThrow(() -> new ApiException("Invalid login"));
        return response(user);
    }

    private AuthDtos.AuthResponse response(User user) {
        return new AuthDtos.AuthResponse(jwt.createToken(user), user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}

