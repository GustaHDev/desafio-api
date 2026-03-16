package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.desafio_api.DTOs.ViaCepResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;

@ActiveProfiles("test")
@RestClientTest(ViaCepService.class)
public class ViaCepServiceTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public RestTemplate restTemplate() {
            return new RestTemplate();
        }
    }

    @Autowired
    private ViaCepService viaCepService;

    @Autowired
    private MockRestServiceServer mockServer;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${viacep.api.url}")
    private String viaCepUrl;

    private String cepValido;
    private String cepInexistente;
    private String cepMalFormatado;
    private String urlCepValido;

    @BeforeEach
    void setup() {
         this.mockServer = MockRestServiceServer.bindTo(viaCepService.getRestTemplate()).build();

        cepValido = "01001000";
        cepInexistente = "00000000";
        cepMalFormatado = "123";

        urlCepValido = viaCepUrl.replace("{cep}", cepValido);
    }

    @Test
    @DisplayName("Deve retornar ViaCepResponse quando o CEP for válido")
    void buscarEnderecoPorCepCase1() throws JsonProcessingException {
        ViaCepResponse mockResponse = new ViaCepResponse();
        mockResponse.setCep("01001-000");
        mockResponse.setLogradouro("Praça da Sé");
        mockResponse.setErro(false);
        String mockJson = objectMapper.writeValueAsString(mockResponse);

        mockServer.expect(requestTo(urlCepValido))
                .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));

        ViaCepResponse result = viaCepService.buscarEnderecoPorCep(cepValido);

        mockServer.verify();
        assertNotNull(result);
        assertEquals("Praça da Sé", result.getLogradouro());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o CEP não for encontrado (erro=true)")
    void buscarEnderecoPorCepCase2() throws JsonProcessingException {
        String urlCepInexistente = viaCepUrl.replace("{cep}", cepInexistente);
        String mockJson = "{\"erro\": true}";

        mockServer.expect(requestTo(urlCepInexistente))
                .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));

        assertThrows(ResourceNotFoundException.class, () -> {
            viaCepService.buscarEnderecoPorCep(cepInexistente);
        });
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o CEP for mal formatado (400 Bad Request)")
    void buscarEnderecoPorCepCase3() {
        String urlCepMalFormatado = viaCepUrl.replace("{cep}", cepMalFormatado);

        mockServer.expect(requestTo(urlCepMalFormatado))
                .andRespond(withBadRequest());

        assertThrows(ResourceNotFoundException.class, () -> {
            viaCepService.buscarEnderecoPorCep(cepMalFormatado);
        });
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar ApiIntegrationException quando a API ViaCep estiver fora (503)")
    void buscarEnderecoPorCepCase4() {
        mockServer.expect(requestTo(urlCepValido))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(ApiIntegrationException.class, () -> {
            viaCepService.buscarEnderecoPorCep(cepValido);
        });
        mockServer.verify();
    }
}