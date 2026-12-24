package org.example.petFirst.model;

import lombok.Data;

@Data
public class Tokens {
    private String authToken;
    private String refreshToken;
}
