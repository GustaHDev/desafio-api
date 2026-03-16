package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import com.gft.desafio_api.models.User;

import io.jsonwebtoken.JwtException;

@ExtendWith(MockitoExtension.class)
public class JwtTokenServiceTest {

    @InjectMocks
    private JwtTokenService jwtTokenService;

    private UserDetails mockUserDetails;

    @BeforeEach
    void setup() {
        mockUserDetails = new User();
        ((User) mockUserDetails).setEmail("teste@email.com");

        ReflectionTestUtils.setField(jwtTokenService, "secretKey",
                "794b72f64612ee01d9320cce32eb59edab2dcfde");

        ReflectionTestUtils.setField(jwtTokenService, "expirationMs",
                "3600000");
    }

    @Test
    @DisplayName("Deve gerar um token JWT válido")
    void generateTokenCase1() {
        String token = jwtTokenService.generateToken(mockUserDetails);

        assertNotNull(token);
        assertEquals(2, token.chars().filter(ch -> ch == '.').count());
    }

    @Test
    @DisplayName("Deve extrair o username (email) de um token válido")
    void extractUsernameCase1() {
        String token = jwtTokenService.generateToken(mockUserDetails);

        String username = jwtTokenService.extractUsername(token);

        assertEquals("teste@email.com", username);
    }

    @Test
    @DisplayName("Deve lançar JwtException se o token for inválido/mal-formado")
    void extractUsernameCase2() {
        String tokenFalso = "Bearer 12345.abc.xyz";

        assertThrows(JwtException.class, () -> {
            jwtTokenService.extractUsername(tokenFalso);
        });
    }

    @Test
    @DisplayName("Deve validar um token com sucesso (username e expiração)")
    void isTokenValidCase1() {
        String token = jwtTokenService.generateToken(mockUserDetails);

        boolean isValid = jwtTokenService.isTokenValid(token, mockUserDetails);

        assertTrue(isValid);
    }

    @Test
    @DisplayName("Não deve validar um token se o username for diferente")
    void isTokenValidCase2() {
        String token = jwtTokenService.generateToken(mockUserDetails);

        UserDetails outroUsuario = new User();
        ((User) outroUsuario).setEmail("outro@email.com");

        boolean isValid = jwtTokenService.isTokenValid(token, outroUsuario);

        assertFalse(isValid);
    }

    @Test
    @DisplayName("Não deve validar um token se estiver expirado")
    void isTokenValidCase3() throws InterruptedException {
        ReflectionTestUtils.setField(jwtTokenService, "expirationMs", "1");

        String tokenExpirado = jwtTokenService.generateToken(mockUserDetails);

        Thread.sleep(10);

        boolean isValid = jwtTokenService.isTokenValid(tokenExpirado, mockUserDetails);

        assertFalse(isValid);
    }

}