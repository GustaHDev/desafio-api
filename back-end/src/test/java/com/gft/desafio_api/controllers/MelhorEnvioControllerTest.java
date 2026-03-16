package com.gft.desafio_api.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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

import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.MelhorEnvioResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;
import com.gft.desafio_api.services.MelhorEnvioService;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class MelhorEnvioControllerTest {

    @MockBean
    MelhorEnvioService melhorEnvioService;

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("POST /melhorenvio/calcular deve retornar status 200 e corpo da resposta")
    @WithMockUser
    void calcularFreteCase1() throws Exception {

        MelhorEnvioResponse response = new MelhorEnvioResponse();
        response.setId(1L);
        response.setName("PAC");
        response.setPrice(27.30);
        response.setDeliveryTime(4);

        List<MelhorEnvioResponse> mockResponseList = List.of(response);

        when(melhorEnvioService.calcularFrete(any(MelhorEnvioRequest.class))).thenReturn(mockResponseList);

        String requestJson = """
                {
                  "from": { "postal_code": "01001000" },
                  "to": { "postal_code": "20010010" },
                  "products": [
                    {
                      "weight": 1.0, "height": 10.0, "width": 15.0, "length": 20.0
                    }
                  ]
                }
                """;

        mockMvc.perform(
                post("/melhorenvio/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("PAC"))
                .andExpect(jsonPath("$[0].price").value(27.30));
    }

    @Test
    @DisplayName("POST /melhorenvio/calcular com body inválido deve retornar 400 Bad Request")
    @WithMockUser
    void calcularFreteCase2_Validation() throws Exception {
        String requestJson = """
                {
                  "from": { },
                  "to": { "postal_code": "20010010" }
                }
                """;

        mockMvc.perform(
                post("/melhorenvio/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Erro de validação"));

        verify(melhorEnvioService, never()).calcularFrete(any(MelhorEnvioRequest.class));
    }

    @Test
    @DisplayName("POST /melhorenvio/calcular deve retornar 503 se o serviço falhar")
    @WithMockUser
    void calcularFreteCase3_ServiceFailure() throws Exception {
        when(melhorEnvioService.calcularFrete(any(MelhorEnvioRequest.class)))
            .thenThrow(new ApiIntegrationException("API Melhor Envio fora do ar"));

        String requestJson = """
        {
          "from": { "postal_code": "01001000" },
          "to": { "postal_code": "20010010" },
          "products": [
            {
              "weight": 1.0, "height": 10.0, "width": 15.0, "length": 20.0, "insurance_value": 100.0
            }
          ]
        }
        """;

        mockMvc.perform(
                post("/melhorenvio/calcular")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.error").value("Serviço indisponível"));
    }

}
