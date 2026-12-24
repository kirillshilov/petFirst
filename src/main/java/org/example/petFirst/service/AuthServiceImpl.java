package org.example.petFirst.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.petFirst.exception.AuthenticationFailed;
import org.example.petFirst.model.LoginDTO;
import org.example.petFirst.model.RefreshTokenDTO;
import org.example.petFirst.model.Tokens;
import org.example.petFirst.model.User;
import org.example.petFirst.repository.UserRepository;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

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
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Обновление токенов пока отключено");
    }
}
