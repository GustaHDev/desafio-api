package com.gft.desafio_api.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gft.desafio_api.DTOs.EnvioRequest;
import com.gft.desafio_api.DTOs.EnvioResponse;
import com.gft.desafio_api.DTOs.FreteResponse;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.Envio;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.services.AuthorizationService;
import com.gft.desafio_api.services.EnvioService;
import com.gft.desafio_api.services.JwtTokenService;

import io.jsonwebtoken.JwtException;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class EnvioControllerTest {

    @MockBean
    private EnvioService envioService;

    @MockBean
    private JwtTokenService jwtTokenService;

    @MockBean
    private AuthorizationService authorizationService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/envios deve retornar status 200 e salvar envio no banco de dados")
    @WithMockUser
    void calcularEnvioCase1() throws Exception {

        EnvioResponse mockEnvioResponse = new EnvioResponse();
        mockEnvioResponse.setNomeRemetente("usuario teste");
        mockEnvioResponse.setEndereco("rua teste, 123");
        mockEnvioResponse.setCepOrigem("01001000");
        mockEnvioResponse.setCepDestino("20010010");
        mockEnvioResponse.setFrete(new FreteResponse());

        when(envioService.processarEnvio(any(EnvioRequest.class))).thenReturn(mockEnvioResponse);

        String envioJson = """
                {
                    "userId": 1,
                    "cepOrigem": "01001000",
                    "cepDestino": "20010010",
                    "larguraCaixa": 30,
                    "alturaCaixa": 10,
                    "comprimentoCaixa": 20
                }
                """;

        mockMvc.perform(
                post("/api/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(envioJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeRemetente").value("usuario teste"))
                .andExpect(jsonPath("$.endereco").value("rua teste, 123"))
                .andExpect(jsonPath("$.cepOrigem").value("01001000"))
                .andExpect(jsonPath("$.cepDestino").value("20010010"));

    }

    @Test
    @DisplayName("POST /api/envios com campos faltantes deve retornar status 400 e NÃO salvar envio no banco de dados")
    @WithMockUser
    void calcularEnvioCase2() throws Exception {

        String envioJson = """
                {
                    "userId": 1,
                    "cepOrigem": "01001000",
                    "larguraCaixa": 30,
                    "alturaCaixa": 10,
                    "comprimentoCaixa": 20
                }
                """;

        mockMvc.perform(
                post("/api/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(envioJson))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Erro de validação"))
                .andExpect(jsonPath("$.fieldErrors.cepDestino")
                        .value("CEP de destino é obrigatório"));

        verify(envioService, never()).processarEnvio(any(EnvioRequest.class));

    }

    @Test
    @DisplayName("POST /api/envios com CEP inválido deve retornar status 404 e NÃO salvar envio no banco de dados")
    @WithMockUser
    void calcularEnvioCase3() throws Exception {

        when(envioService.processarEnvio(any(EnvioRequest.class))).thenThrow(new ResourceNotFoundException(("CEP não encontrado: 12222222")));

        String envioJson = """
                {
                    "userId": 1,
                    "cepOrigem": "01001000",
                    "cepDestino": "12222222",
                    "larguraCaixa": 30,
                    "alturaCaixa": 10,
                    "comprimentoCaixa": 20
                }
                """;

        mockMvc.perform(
                post("/api/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(envioJson))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.message")
                        .value("CEP não encontrado: 12222222"));

        verify(envioService, times(1)).processarEnvio(any(EnvioRequest.class));

    }

    @Test
    @DisplayName("GET /api/envios/{id} deve retornar status ok e envio no body")
    @WithMockUser
    void getEnvioByIdCase1() throws Exception {

        Envio mockEnvio = new Envio();
        mockEnvio.setId(1L);
        mockEnvio.setUser(new User());
        mockEnvio.setCepOrigem("01001000");
        mockEnvio.setCepDestino("20010010");
        mockEnvio.setLarguraCaixa(30D);
        mockEnvio.setAlturaCaixa(10D);
        mockEnvio.setComprimentoCaixa(20D);
        mockEnvio.setValorPac(17.30);
        mockEnvio.setPrazoPac(7);
        mockEnvio.setValorSedex(22.50);
        mockEnvio.setPrazoSedex(3);

        when(envioService.findById(1L)).thenReturn(mockEnvio);

        mockMvc.perform(
            get("/api/envios/1")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.cepOrigem").value("01001000"))
            .andExpect(jsonPath("$.cepDestino").value("20010010"));

    }

    @Test
    @DisplayName("GET /api/envios/{idNaoExistente} deve retornar status 404")
    @WithMockUser
    void getEnvioByIdCase2() throws Exception {

        when(envioService.findById(99L)).thenThrow(new ResourceNotFoundException("Envio não encontrado. ID: 99"));

        mockMvc.perform(
            get("/api/envios/99")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Recurso não encontrado"))
            .andExpect(jsonPath("$.message").value("Envio não encontrado. ID: 99"));

    }

    @Test
    @DisplayName("Deve autenticar com sucesso com um token JWT válido")
    void securityFilterCase1() throws Exception {

        String token = "token.valido.123";
        String userEmail = "teste@email.com";
        UserDetails mockUser = new User();
        ((User)mockUser).setEmail(userEmail);

        when(jwtTokenService.extractUsername(token)).thenReturn(userEmail);
        when(authorizationService.loadUserByUsername(userEmail)).thenReturn(mockUser);
        when(jwtTokenService.isTokenValid(token, mockUser)).thenReturn(true);

        when(envioService.findById(1L)).thenReturn(new Envio());

        mockMvc.perform(
                get("/api/envios/1")
                    .header("Authorization", "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve falhar a autenticação com um token JWT inválido (expirado/mal-formado)")
    void securityFilterCase2() throws Exception {
        String tokenInválido = "token.invalido.456";

        when(jwtTokenService.extractUsername(tokenInválido))
            .thenThrow(new JwtException("Token expirado"));

        mockMvc.perform(
                get("/api/envios/1")
                    .header("Authorization", "Bearer " + tokenInválido)
                    .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden()); 
    }

}
