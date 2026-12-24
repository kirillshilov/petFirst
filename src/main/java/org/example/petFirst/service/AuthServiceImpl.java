package org.example.petFirst.service;

import org.example.petFirst.model.LoginDTO;
import org.example.petFirst.model.RefreshTokenDTO;
import org.example.petFirst.model.Tokens;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public Tokens login(LoginDTO loginDTO) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Выдача токенов пока отключена");
    }

    @Override
    public Tokens refresh(RefreshTokenDTO refreshToken) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Обновление токенов пока отключено");
    }
}
