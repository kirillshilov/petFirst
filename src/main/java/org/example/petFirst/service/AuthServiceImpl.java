package org.example.petFirst.service;

import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.petFirst.exception.AuthenticationFailed;
import org.example.petFirst.exception.RegistrationException;
import org.example.petFirst.model.*;
import org.example.petFirst.repository.UserRepository;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public RegUserResponseDTO registration(RegistrationDTO registrationDTO) {
        User user = userRepository.findUserByLogin(registrationDTO.getLogin());
        if (user != null) {
            throw new RegistrationException("User login already exist");
        }
        user = new User();
        user.setLogin(registrationDTO.getLogin());
        user.setPasswordHash(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setName(registrationDTO.getName());
        user.setRole(registrationDTO.getRole());
        userRepository.save(user);
        return RegUserResponseDTO.builder().userId(user.getId()).build();
    }

    @Override
    @Transactional
    public Tokens login(LoginDTO loginDTO) {
        User user = userRepository.findUserByLogin(loginDTO.getLogin());
        if (user == null) {
            throw new AuthenticationFailed("User not found");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationFailed("Wrong password");
        }
        Tokens tokens = new Tokens();
        String refreshToken = jwtService.createRefreshToken(user);
        tokens.setAuthToken(jwtService.createAccessToken(user));
        tokens.setRefreshToken(refreshToken);
        user.setRefreshToken(jwtService.hashToken(refreshToken));
        return tokens;
    }

    @Override
    public Tokens refresh(RefreshTokenDTO refreshToken) {
        Claims claims = jwtService.parse(refreshToken.getRefreshToken());
        if (claims.isEmpty()) {
            throw new AuthenticationFailed("Claims is empty");
        }
        if (!"refresh".equals(claims.get("type"))) {
            throw new AuthenticationFailed("Wrong token type");
        }
        long userId;
        try {
            userId = Long.parseLong(claims.getSubject());
        } catch (NumberFormatException e) {
            throw new AuthenticationFailed("Wrong userId format");
        }
        User user = userRepository.findUserById(userId);
        if (user == null) {
            throw new AuthenticationFailed("User Not found");
        }
        if (jwtService.validateRefreshTokenHash(refreshToken.getRefreshToken(), user.getRefreshToken())) {
            Tokens tokens = new Tokens();
            tokens.setRefreshToken(refreshToken.getRefreshToken());
            tokens.setAuthToken(jwtService.createAccessToken(user));
            return tokens;
        } else {
            throw new AuthenticationFailed("Invalid refresh Token");
        }
    }
}
