package com.loja.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciais inválidas");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        String msg = ex.getMessage();

        if (msg != null && (
                msg.contains("não encontrado") ||
                msg.contains("nao encontrado") ||
                msg.contains("inativo"))) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }

        if (msg != null && (
                msg.contains("já registado") ||
                msg.contains("já está em uso"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(msg);
        }

        if (msg != null && (
                msg.contains("incorreta") ||
                msg.contains("inválido"))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(msg);
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(msg);
    }
}