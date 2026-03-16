package com.gft.desafio_api.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gft.desafio_api.models.User;
import com.gft.desafio_api.services.JwtTokenService;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class AuthenticationControllerTest {

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtTokenService jwtTokenService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /auth/login deve retornar o token e status 200 ok")
    void loginCase1() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setName("usuario teste");
        user.setEmail("usuario@teste.com");
        user.setPassword("senhaValida123");

        Authentication auth = new UsernamePasswordAuthenticationToken(
                user,
                null,
                user.getAuthorities());

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(auth);

        when(jwtTokenService.generateToken(any(User.class)))
            .thenReturn("mock.jwt.token.123");

        String loginJson = """
                {
                  "email": "usuario@teste.com",
                  "password": "senhaValida123"
                }
                """;

        mockMvc.perform(
                post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock.jwt.token.123"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtTokenService).generateToken(user);
    }

    @Test
    @DisplayName("POST /auth/login com credenciais inválidas deve retornar 401 Unauthorized")
    void loginCase2_BadCredentials() throws Exception {
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Credenciais inválidas"));
        
        String loginJson = """
        {
          "email": "usuario@teste.com",
          "password": "senhaErrada"
        }
        """;

        mockMvc.perform(
                post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson))
            .andExpect(status().isUnauthorized());

        verify(jwtTokenService, never()).generateToken(any());
    }

}
