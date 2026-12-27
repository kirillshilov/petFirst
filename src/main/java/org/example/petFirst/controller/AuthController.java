package org.example.petFirst.controller;

import lombok.RequiredArgsConstructor;
import org.example.petFirst.model.*;
import org.example.petFirst.service.interfaces.AuthService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;


@RestController
@RequiredArgsConstructor
@RequestMapping("api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseIdDTO registration (@RequestBody @Valid RegistrationDTO registrationDTO){
        return authService.registration(registrationDTO);
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }
    @GetMapping ("/me")
    public UserDTO me (){
        return authService.me();
    }
}
