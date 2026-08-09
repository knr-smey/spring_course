package com.example.pos_sys.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.pos_sys.services.JwtService;
import tools.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtInterceptor(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {

        // get token from header
        String header = request.getHeader("Authorization");

        // check token have or not
        if (header == null || header.isBlank()) {
            return reject(response, "Authorization token is required");
        }

        // remove "Bearer " prefix from token
        String token = header.startsWith("Bearer ") ? header.substring(7) : header;

        try {
            // validate token (throws when invalid/expired)
            Claims claims = jwtService.extractAllClaims(token);
            request.setAttribute("claims", claims);
            return true;
        } catch (RuntimeException e) {
            return reject(response, "Invalid or expired token");
        }
    }

    // write error response with same style as controllers
    private boolean reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(
                java.util.Map.of("status", "Error", "message", message)));
        return false;
    }
}
