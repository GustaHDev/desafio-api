package com.gft.desafio_api.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gft.desafio_api.DTOs.ViaCepResponse;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.services.ViaCepService;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ViaCepControllerTest {

    @MockBean
    private ViaCepService viaCepService;

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("GET /viacep/{cep} deve retornar status 200 e corpo do cep")
    @WithMockUser
    void buscarPorCepCase1() throws Exception {

        String cep = "01001000";

        ViaCepResponse response = new ViaCepResponse();
        response.setCep(cep);
        response.logradouro("Praça da Sé");
        response.setBairro("Sé");
        response.setLocalidade("São Paulo");

        when(viaCepService.buscarEnderecoPorCep(cep)).thenReturn(response);

        mockMvc.perform(
            get("/viacep/01001000")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cep").value(cep))
            .andExpect(jsonPath("$.logradouro").value("Praça da Sé"))
            .andExpect(jsonPath("$.bairro").value("Sé"))
            .andExpect(jsonPath("$.localidade").value("São Paulo"));

    }

        @Test
    @DisplayName("GET /viacep/{cepInvalido} deve retornar status 404")
    @WithMockUser
    void buscarPorCepCase2() throws Exception {

        String cep = "12222222";

        when(viaCepService.buscarEnderecoPorCep(cep)).thenThrow(new ResourceNotFoundException("Formato de CEP inválido: " + cep));

        mockMvc.perform(
            get("/viacep/12222222")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Recurso não encontrado"))
            .andExpect(jsonPath("$.message").value("Formato de CEP inválido: " + cep));

    }

}
