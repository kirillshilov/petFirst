package org.example.petFirst.model;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class LoginDTO {
    @NotBlank
    private String login;
    @NotBlank
    private String password;
}
