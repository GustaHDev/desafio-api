package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.MelhorEnvioResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;

@ActiveProfiles("test")
@RestClientTest(MelhorEnvioService.class)
public class MelhorEnvioServiceTest {

    @TestConfiguration
    static class RestTemplateTestConfig {
        @Bean
        public RestTemplate restTemplate() {
            return new RestTemplate();
        }
    }

    @Autowired
    private MelhorEnvioService melhorEnvioService;

    @Autowired
    private MockRestServiceServer mockServer;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${melhorenvio.api.url}")
    private String apiUrl;

    @BeforeEach
    void setup() {
        this.mockServer = MockRestServiceServer.bindTo(melhorEnvioService.getRestTemplate()).build();
    }

    @Test
    @DisplayName("Deve retornar lista de fretes quando o cálculo for bem-sucedido")
    void calcularFreteCase1() throws JsonProcessingException {
        MelhorEnvioRequest mockRequest = new MelhorEnvioRequest();
        
        MelhorEnvioResponse mockResponsePAC = new MelhorEnvioResponse();
        mockResponsePAC.setName("PAC");
        mockResponsePAC.setPrice(25.0);
        MelhorEnvioResponse[] mockResponseArray = { mockResponsePAC };

        String mockJson = objectMapper.writeValueAsString(mockResponseArray);

        mockServer.expect(requestTo(apiUrl))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));

        List<MelhorEnvioResponse> result = melhorEnvioService.calcularFrete(mockRequest);

        mockServer.verify();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PAC", result.get(0).getName());
    }

    @Test
    @DisplayName("Deve lançar ApiIntegrationException quando a API do Melhor Envio falhar")
    void calcularFreteCase2() {
        MelhorEnvioRequest mockRequest = new MelhorEnvioRequest();

        mockServer.expect(requestTo(apiUrl))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withServerError());

        assertThrows(ApiIntegrationException.class, () -> {
            melhorEnvioService.calcularFrete(mockRequest);
        });
        
        mockServer.verify();
    }
}