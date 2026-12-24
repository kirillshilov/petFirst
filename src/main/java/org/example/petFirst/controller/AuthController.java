package org.example.petFirst.controller;

import lombok.RequiredArgsConstructor;
import org.example.petFirst.model.LoginDTO;
import org.example.petFirst.model.Tokens;
import org.example.petFirst.model.RefreshTokenDTO;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public Tokens login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }
    @PostMapping("/refresh")
    public Tokens refresh(@Valid @RequestBody RefreshTokenDTO refreshToken){
        return authService.refresh(refreshToken);
    }
}
