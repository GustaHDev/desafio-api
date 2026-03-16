package com.gft.desafio_api.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.gft.desafio_api.DTOs.UserResponse;
import com.gft.desafio_api.exceptions.ForbbidenException;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.models.User.CreateUser;
import com.gft.desafio_api.models.User.UpdateUser;
import com.gft.desafio_api.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Encontra usuário pelo id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {
        UserResponse obj = this.userService.findResponseById(id);

        return ResponseEntity.ok().body(obj);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Encontra usuário pelo email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<User> findByEmail(@PathVariable String email) {
        User obj = this.userService.findByEmail(email);

        return ResponseEntity.ok().body(obj);
    }

    @PostMapping
    @Operation(summary = "Cria um novo usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (campos faltando)"),
            @ApiResponse(responseCode = "409", description = "Email já cadastrado (Conflito)")
    })
    public ResponseEntity<Void> createUser(@Validated(CreateUser.class) @RequestBody User obj) {
        log.info("[user controller] MÉTODO createUser executado");
        
        this.userService.createUser(obj);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(obj.getId()).toUri();

        return ResponseEntity.created(uri).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza usuário pelo id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário atualizado"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (campos faltando)"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Email já cadastrado (Conflito)")
    })
    public ResponseEntity<Void> updateUser(@PathVariable Long id, @Validated(UpdateUser.class) @RequestBody User obj) {
        obj.setId(id);
        this.userService.updateUser(obj);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário deletado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Token inválid/expirado ou id diferente do request")})
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication authentication) {
        User authenticatedUser = (User) authentication.getPrincipal();

        if (!authenticatedUser.getId().equals(id)) {
            throw new ForbbidenException("Acesso negado. Você só pode deletar sua própria conta");
        }

        this.userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
