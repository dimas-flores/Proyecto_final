package com.ejemplo.msinventario.config;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;

/** Devuelve los errores como {"mensaje": "..."} para que el frontend los muestre. */
@RestControllerAdvice
public class ManejadorErrores {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> negocio(ResponseStatusException e) {
        return responder(e.getStatusCode(), e.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
        var error = e.getBindingResult().getFieldErrors().get(0);
        return responder(HttpStatus.BAD_REQUEST, error.getField() + ": " + error.getDefaultMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String, String>> duplicado(DataIntegrityViolationException e) {
        return responder(HttpStatus.CONFLICT, "La operación ya fue registrada o viola una restricción");
    }

    private ResponseEntity<Map<String, String>> responder(HttpStatusCode estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", mensaje));
    }
}
