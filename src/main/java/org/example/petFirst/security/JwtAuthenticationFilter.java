package org.example.petFirst.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.petFirst.service.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        String token;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        } else {
            setNullSecurityContext();
            chain.doFilter(request, response);
            return;
        }
        Claims claims = null;
        try {
            claims = jwtService.parse(token);
        } catch (RuntimeException e) {
            setNullSecurityContext();
            chain.doFilter(request, response);
            return;
        }
        if (claims == null) {
            setNullSecurityContext();
            response.sendError(401);
            return;
        }
        if (!"access".equals(claims.get("type"))) {
            setNullSecurityContext();
            response.sendError(401);
            return;
        }
        String userId;
        String role;
        try {
            userId = claims.getSubject();
            role = claims.get("role", String.class);
        } catch (Exception e) {
            setNullSecurityContext();
            response.sendError(401);
            return;
        }
        if (userId == null || userId.isBlank() || role == null || role.isBlank()) {
            setNullSecurityContext();
            response.sendError(401);
            return;
        }
        Authentication authentication = new UsernamePasswordAuthenticationToken(userId, null, List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request, response);
    }

    private void setNullSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(null);
    }
}


