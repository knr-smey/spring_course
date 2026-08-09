package com.example.pos_sys.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pos_sys.dtos.users.LoginRequestDTO;
import com.example.pos_sys.dtos.users.RegisterRequestDTO;
import com.example.pos_sys.mappers.UserMapper;
import com.example.pos_sys.models.Users;
import com.example.pos_sys.repositories.UserRepository;

import io.jsonwebtoken.Claims;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // extract user info from JWT token
    public Map<String, Object> me(String token) {
        
        // check token have or not
        if (token == null || token.isBlank()) {
            return Map.of("status", "Error", "message", "Authorization token is required");
        }

        // remove "Bearer " prefix from token
        String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;

        try {
            // extract claims from token
            Claims claims = jwtService.extractAllClaims(jwt);

            // get email from token (subject)
            String email = claims.getSubject();

            // find user in database by email
            Users user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> response = new HashMap<>();
            response.put("status", "Success");
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("roles", user.getRoles());
            return response;
        } catch (RuntimeException e) {
            return Map.of("status", "Error", "message", e.getMessage());
        }
    }

    // {email,password}
    public Map<String, Object> login(LoginRequestDTO dto) {
        // find user by email
        Users user = userRepository.findByEmail(dto.getEmail())
                .orElse(null);

        // check user have or not
        if (user == null) {
            return Map.of("status", "Error", "message", "Email or Password is incorrect");
        }

        // check password match or not
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return Map.of("status", "Error", "message", "Email or Password is incorrect");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("message", "Login successfully");
        response.put("token", jwtService.generateToken(user));
        response.put("tokenType", "Bearer");
        response.put("id", user.getId());
        response.put("email", user.getEmail());
        response.put("roles", user.getRoles());
        return response;
    }

    // {email,password}
    @Transactional
    public Map<String, Object> register(RegisterRequestDTO dto) {
        // check password == confirm password 
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return Map.of("status", "Error", "message", "Password and Confirm Password do not match");
        }

        // checke email have or not
        if (userRepository.existsByEmail(dto.getEmail())) {
            return Map.of("status", "Error", "message", "Email is already registered");
        }

        // set data to entity
        Users user = userMapper.toEntity(dto);

        // hash password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // save data to database use jpa.save
        Users saved = userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("token", jwtService.generateToken(saved));
        response.put("tokenType", "Bearer");
        response.put("id", saved.getId());
        response.put("email", saved.getEmail());
        return response;
    }
}
