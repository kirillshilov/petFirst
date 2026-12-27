package org.example.petFirst.exception.handler;

import org.example.petFirst.exception.DefaultException;
import org.example.petFirst.exception.RegistrationException;
import org.example.petFirst.exception.AuthenticationFailed;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class DefaultHandler {
    @ExceptionHandler(AuthenticationFailed.class)
    public ResponseEntity<String> handleAuthenticationFailed(AuthenticationFailed exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(exception.getMessage());
    }
    @ExceptionHandler(RegistrationException.class)
    public ResponseEntity<String> handleRegistrationFailed(RegistrationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }
    @ExceptionHandler(DefaultException.class)
    public ResponseEntity<String> handleDefaultFailed(DefaultException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }
}
