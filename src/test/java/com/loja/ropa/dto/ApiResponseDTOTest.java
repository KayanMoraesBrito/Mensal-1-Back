package com.loja.ropa.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiResponseDTOTest {

    @Test
    void exposesStatusMessageAndData() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>(201, "Criado", "produto-1");

        assertEquals(201, response.status());
        assertEquals("Criado", response.message());
        assertEquals("produto-1", response.data());
    }
}
