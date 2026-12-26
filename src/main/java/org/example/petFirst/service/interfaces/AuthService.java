package org.example.petFirst.service.interfaces;

import jakarta.validation.Valid;
import org.example.petFirst.model.*;


public interface AuthService {
    Tokens login(LoginDTO loginDTO);
    Tokens refresh(RefreshTokenDTO refreshToken);

    RegUserResponseDTO registration(@Valid RegistrationDTO registrationDTO);
}
