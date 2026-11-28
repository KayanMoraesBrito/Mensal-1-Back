package com.loja.ropa.controller;

import com.loja.ropa.client.ViaCepClient;
import com.loja.ropa.dto.CepResponseDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CepControllerTest {

    @Test
    void buscarDelegatesCepToClient() {
        ViaCepClient client = mock(ViaCepClient.class);
        CepResponseDTO response = new CepResponseDTO("01001-000", "Praça da Sé", "Sé", "São Paulo", "SP");
        when(client.buscarCep("01001000")).thenReturn(response);

        CepResponseDTO result = new CepController(client).buscar("01001000");

        assertEquals(response, result);
        verify(client).buscarCep("01001000");
    }
}
