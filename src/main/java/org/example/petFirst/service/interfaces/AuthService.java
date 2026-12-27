package org.example.petFirst.service.interfaces;

import jakarta.validation.Valid;
import org.example.petFirst.model.*;


public interface AuthService {
    Token login(LoginDTO loginDTO);

    ResponseIdDTO registration(@Valid RegistrationDTO registrationDTO);

    UserDTO me();
}
