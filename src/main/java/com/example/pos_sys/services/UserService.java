package com.example.pos_sys.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pos_sys.dtos.users.RegisterRequestDTO;
import com.example.pos_sys.mappers.UserMapper;
import com.example.pos_sys.models.Users;
import com.example.pos_sys.repositories.UserRepository;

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

    @Transactional
    public Map<String, Object> register(RegisterRequestDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return Map.of("status", "Error", "message", "Password and Confirm Password do not match");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            return Map.of("status", "Error", "message", "Email is already registered");
        }

        Users user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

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
