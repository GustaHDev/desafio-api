package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.gft.desafio_api.models.User;
import com.gft.desafio_api.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
public class AuthorizationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthorizationService authorizationService;

    @Test
    @DisplayName("Deve retornar UserDetails quando encontrar usuário por email")
    void loadUserByUsernameCase1() {
        
        String email = "usuario@teste.com";

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName("usuario teste");
        mockUser.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(mockUser));

        UserDetails userDetails = authorizationService.loadUserByUsername(email);

        assertNotNull(userDetails);
        assertEquals(email, userDetails.getUsername());
        assertEquals(mockUser, userDetails);

    }

    @Test
    @DisplayName("Deve lançar UsernameNotFoundException quando não encontrar usuário por email")
    void loadUserByUsernameCase2_NotFound() {
        String email = "fantasma@teste.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class, 
            () -> {
                authorizationService.loadUserByUsername(email);
            }
        );
        
        assertEquals("Não foi possível encontrar um usuário com o email: " + email, exception.getMessage());
    }

}
