package com.loja.ropa.exception;

import com.loja.ropa.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundReturns404WithMessageAndTimestamp() {
        ResponseEntity<Map<String, Object>> response = handler.notFound(
                new ResourceNotFoundException("Produto não encontrado"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Produto não encontrado", response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void responseStatusReturnsReason() {
        ResponseEntity<Map<String, Object>> response = handler.responseStatus(
                new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Estoque insuficiente", response.getBody().get("detail"));
    }

    @Test
    void responseStatusUsesFallbackWhenReasonIsMissing() {
        ResponseEntity<Map<String, Object>> response = handler.responseStatus(
                new ResponseStatusException(HttpStatus.BAD_REQUEST));

        assertEquals("A solicitação não pôde ser concluída.", response.getBody().get("detail"));
    }

    @Test
    void validationReturnsFieldErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("product", "name", "não pode ficar em branco")));

        ResponseEntity<Map<String, Object>> response = handler.validation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("name", "não pode ficar em branco"), response.getBody().get("errors"));
    }

    @Test
    void constraintViolationReturnsBadRequest() {
        ConstraintViolationException exception = new ConstraintViolationException("valor inválido", Set.of());

        ResponseEntity<String> response = handler.constraint(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("valor inválido", response.getBody());
    }
}
