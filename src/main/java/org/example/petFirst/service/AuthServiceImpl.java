package org.example.petFirst.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.petFirst.exception.AuthenticationFailed;
import org.example.petFirst.exception.RegistrationException;
import org.example.petFirst.model.*;
import org.example.petFirst.repository.UserRepository;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.security.core.context.SecurityContextHolder;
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
    public ResponseIdDTO registration(RegistrationDTO registrationDTO) {
        User user = userRepository.findUserByUsername(registrationDTO.getLogin());
        if (user != null) {
            throw new RegistrationException("User login already exist");
        }
        user = new User();
        user.setUsername(registrationDTO.getLogin());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setRole(registrationDTO.getRole());
        userRepository.save(user);
        return ResponseIdDTO.builder().id(user.getId()).build();
    }

    @Override
    public UserDTO me() {
        String userId = String.valueOf(SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        User user = userRepository.findUserById(userId);
        if (user != null) {
            return UserDTO.builder().id(userId).username(user.getUsername()).role(user.getRole()).build();
        }
        return null;
    }

    @Override
    @Transactional
    public Token login(LoginDTO loginDTO) {
        User user = userRepository.findUserByUsername(loginDTO.getLogin());
        if (user == null) {
            throw new AuthenticationFailed("User not found");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new AuthenticationFailed("Wrong password");
        }
        Token token = new Token();
        token.setAuthToken(jwtService.createAccessToken(user));
        return token;
    }
}
