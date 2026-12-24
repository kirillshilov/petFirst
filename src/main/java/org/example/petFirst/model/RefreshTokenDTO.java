package org.example.petFirst.model;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class RefreshTokenDTO {
    @NotBlank
    private String refreshToken;
}
