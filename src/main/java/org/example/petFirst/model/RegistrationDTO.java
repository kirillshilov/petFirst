package org.example.petFirst.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class RegistrationDTO {
    @NotBlank
    @Length (max = 50)
    private String login;
    @NotBlank
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
            message = "Пароль должен содержать минимум 8 символов, строчную и заглавную буквы и цифру"
    )
    private String password;
    @NotBlank
    @Length (max = 50)
    private String name;
    @NotNull
    private Role role = Role.ROLE_USER;
}
