package com.minimarket.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> mensajes = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            mensajes.put(error.getField(), error.getDefaultMessage());
        }
        return badRequest("Solicitud inválida", mensajes);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return badRequest("Cuerpo de la petición inválido",
                "El body está vacío, no es un JSON válido, o no coincide con la estructura esperada");
    }

    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<Map<String, Object>> handleRelacionInvalida(InvalidDataAccessApiUsageException ex) {
        return badRequest("Relación inválida",
                "Uno de los objetos relacionados (categoria, producto, usuario, etc.) no existe. " +
                        "Verifica que estés enviando el 'id' de un registro ya creado, no un objeto nuevo.");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEntidadNoEncontrada(EntityNotFoundException ex) {
        return badRequest("Referencia no encontrada", ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> badRequest(String error, Object mensajes) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", error);
        body.put("mensajes", mensajes);
        return ResponseEntity.badRequest().body(body);
    }
}