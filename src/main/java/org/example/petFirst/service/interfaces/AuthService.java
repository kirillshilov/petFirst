package org.example.petFirst.service.interfaces;

import org.example.petFirst.model.LoginDTO;
import org.example.petFirst.model.RefreshTokenDTO;
import org.example.petFirst.model.Tokens;


public interface AuthService {
    Tokens login(LoginDTO loginDTO);
    Tokens refresh(RefreshTokenDTO refreshToken);
}
