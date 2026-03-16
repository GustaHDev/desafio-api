package com.gft.desafio_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.services.UserService;

import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class UserControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private UserService userService;

        @Test
        @DisplayName("POST /user deve criar usuário e retornar status 201")
        void createUserCase1() throws Exception {
                User newUser = new User();
                newUser.setId(1L);
                newUser.setName("user valido");
                newUser.setEmail("email@valido.com");
                newUser.setPassword("senhaValida123");
                newUser.setEndereco("Rua valida, 123");

                when(userService.createUser(any(User.class))).thenReturn(newUser);

                String userJson = """
                                {
                                  "name": "user valido",
                                  "email": "email@valido.com",
                                  "password": "senhaValida123",
                                  "endereco": "Rua valida, 123"
                                }
                                """;

                mockMvc.perform(
                                post("/user")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(userJson))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "http://localhost/user/"));
        }

        @Test
        @DisplayName("POST /user com senha curta deve retornar 400 bad request")
        void createUserCase2() throws Exception {
                User invalidUser = new User();
                invalidUser.setId(1L);
                invalidUser.setName("user invalido");
                invalidUser.setEmail("email@invalido.com");
                invalidUser.setPassword("senha");
                invalidUser.setEndereco("Rua invalida, 123");

                when(userService.createUser(any(User.class))).thenReturn(invalidUser);

                String userJson = """
                                {
                                  "name": "user invalido",
                                  "email": "email@invalido.com",
                                  "password": "senha",
                                  "endereco": "Rua invalida, 123"
                                }
                                """;

                mockMvc.perform(
                                post("/user")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(userJson))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Erro de validação"))
                                .andExpect(jsonPath("$.fieldErrors.password")
                                                .value("size must be between 8 and 20"));

        }

        @Test
        @DisplayName("POST /user deve retornar 409 Conflict se o email já existir")
        void createUserCase3() throws Exception {
                doThrow(new DataIntegrityViolationException("Violação da integridade dos dados"))
                                .when(userService).createUser(any(User.class));

                String userJson = """
                                {
                                  "name": "user valido",
                                  "email": "email@jaexiste.com",
                                  "password": "senhaValida123",
                                  "endereco": "Rua valida, 123"
                                }
                                """;

                mockMvc.perform(
                                post("/user")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(userJson))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").value("Conflito de dados"));
        }

        @Test
        @DisplayName("GET /user/{id} deve retornar 200 se usuário existir")
        @WithMockUser
        void getUserByIdCase1() throws Exception {
                User newUser = new User();
                newUser.setId(1L);
                newUser.setName("user valido");
                newUser.setEmail("email@valido.com");
                newUser.setEndereco("Rua valida, 123");

                when(userService.findById(1L)).thenReturn(newUser);

                mockMvc.perform(
                                get("/user/1")
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1L))
                                .andExpect(jsonPath("$.name").value("user valido"))
                                .andExpect(jsonPath("$.email").value("email@valido.com"))
                                .andExpect(jsonPath("$.endereco").value("Rua valida, 123"))
                                .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        @DisplayName("GET /user/{idNaoExistente} deve retornar 404")
        @WithMockUser
        void getUserByIdCase2() throws Exception {
                Long id = 99L;

                when(userService.findById(id)).thenThrow(new ResourceNotFoundException("Recurso não encontrado"));

                mockMvc.perform(
                                get("/user/99")
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Recurso não encontrado"))
                                .andExpect(jsonPath("$.path").value("/user/99"));
        }

        @Test
        @DisplayName("GET /user/email/{email} deve retornar 200 se usuário existir")
        @WithMockUser
        void getUserEmailCase1() throws Exception {

                User newUser = new User();
                newUser.setId(1L);
                newUser.setName("user valido");
                newUser.setEmail("email@valido.com");
                newUser.setEndereco("Rua valida, 123");

                when(userService.findByEmail("email@valido.com")).thenReturn(newUser);

                mockMvc.perform(
                                get("/user/email/email@valido.com")
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1L))
                                .andExpect(jsonPath("$.name").value("user valido"))
                                .andExpect(jsonPath("$.email").value("email@valido.com"))
                                .andExpect(jsonPath("$.endereco").value("Rua valida, 123"))
                                .andExpect(jsonPath("$.password").doesNotExist());

        }

        @Test
        @DisplayName("GET /user/email/{emailNaoExiste} deve retornar 404")
        @WithMockUser
        void getUserEmailCase2() throws Exception {

                String email = "email@inexistente.com";

                when(userService.findByEmail(email)).thenThrow(new ResourceNotFoundException("Recurso não encontrado"));

                mockMvc.perform(
                                get("/user/email/email@inexistente.com")
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Recurso não encontrado"))
                                .andExpect(jsonPath("$.path").value("/user/email/email@inexistente.com"));

        }

        @Test
        @DisplayName("PUT /user/{id} deve atualizar usuário")
        @WithMockUser
        void updateUserCase1() throws Exception {

                User newUser = new User();
                newUser.setId(1L);
                newUser.setName("user novo");
                newUser.setEmail("email@novo.com");
                newUser.setPassword("senhaNova123");
                newUser.setEndereco("Rua nova, 123");

                when(userService.updateUser(any(User.class))).thenReturn(newUser);

                String newUserJson = """
                                {
                                  "name": "user novo",
                                  "email": "email@novo.com",
                                  "password": "senhaNova123",
                                  "endereco": "Rua nova, 123"
                                }
                                """;

                mockMvc.perform(
                                put("/user/1")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(newUserJson))
                                .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("PUT /user/{idNaoExistente} deve lançar ResourceNotFoundException")
        @WithMockUser
        void updateUserCase2() throws Exception {

                User ghostUser = new User();
                ghostUser.setId(99L);
                ghostUser.setEmail("ghost@email.com");

                when(userService.updateUser(any(User.class)))
                                .thenThrow(new ResourceNotFoundException("Recurso não encontrado"));

                String newUserJson = """
                                {
                                  "name": "user novo",
                                  "email": "email@novo.com",
                                  "password": "senhaNova123",
                                  "endereco": "Rua nova, 123"
                                }
                                """;

                mockMvc.perform(
                                put("/user/99")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(newUserJson))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("DELETE /user/{id} quando for o mesmo id do usuario deve deletar usuário com sucesso")
        @WithMockUser
        void deleteUserCase1() throws Exception {

                User usuarioLogado = new User();
                usuarioLogado.setId(1L);
                usuarioLogado.setName("user novo");
                usuarioLogado.setEmail("email@novo.com");
                usuarioLogado.setPassword("senhaNova123");
                usuarioLogado.setEndereco("Rua nova, 123");

                Authentication auth = new UsernamePasswordAuthenticationToken(
                                usuarioLogado,
                                null,
                                usuarioLogado.getAuthorities());

                when(userService.findById(1L)).thenReturn(usuarioLogado);

                doNothing().when(userService).deleteUser(1L);

                mockMvc.perform(
                                delete("/user/1")
                                                .with(authentication(auth))
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());

        }

        @Test
        @DisplayName("DELETE /user/{id} deve retornar 403 Forbidden se o ID for de outro usuário")
        void deleteUserCase2() throws Exception {

                User usuarioLogado = new User();
                usuarioLogado.setId(1L);
                usuarioLogado.setEmail("email@logado.com");

                Authentication auth = new UsernamePasswordAuthenticationToken(
                                usuarioLogado,
                                null,
                                usuarioLogado.getAuthorities());

                mockMvc.perform(
                                delete("/user/99")
                                                .with(authentication(auth))
                                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error").value("Acesso negado"))
                                .andExpect(jsonPath("$.message")
                                                .value("Acesso negado. Você só pode deletar sua própria conta"));

                verify(userService, never()).deleteUser(anyLong());
        }

        @Test
        @DisplayName("DELETE /user/{id} deve retornar 404 Not Found se o usuário não existir")
        void deleteUserCase3() throws Exception {

                User usuarioLogado = new User();
                usuarioLogado.setId(1L);
                usuarioLogado.setEmail("email@logado.com");

                Authentication auth = new UsernamePasswordAuthenticationToken(
                                usuarioLogado,
                                null,
                                usuarioLogado.getAuthorities());

                doThrow(new ResourceNotFoundException("Recurso não encontrado")).when(userService).deleteUser(1L);

                mockMvc.perform(
                                delete("/user/1")
                                                .with(authentication(auth))
                                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Recurso não encontrado"));
        }

}
