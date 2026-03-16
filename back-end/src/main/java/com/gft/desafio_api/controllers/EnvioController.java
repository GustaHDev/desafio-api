package com.gft.desafio_api.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gft.desafio_api.DTOs.EnvioRequest;
import com.gft.desafio_api.DTOs.EnvioResponse;
import com.gft.desafio_api.models.Envio;
import com.gft.desafio_api.services.EnvioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @PostMapping("/envios")
    @Operation(summary = "Calcula e cadastra um envio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Envio cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (campos faltando)"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "404", description = "userId não encontrado"),
            @ApiResponse(responseCode = "503", description = "Serviço indisponível"),
            @ApiResponse(responseCode = "500", description = "Erro inesperado")
    })
    public ResponseEntity<EnvioResponse> calcularEnvio(@Valid @RequestBody EnvioRequest request) {
        EnvioResponse response = envioService.processarEnvio(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/envios/{id}")
        @Operation(summary = "Encontra envio pelo id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Envio encontrado"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "404", description = "Envio não encontrado"),
            @ApiResponse(responseCode = "500", description = "Erro inesperado")
    })
    public ResponseEntity<Envio> findById(@PathVariable Long id) {
        Envio obj = this.envioService.findById(id);
        return ResponseEntity.ok().body(obj);
    }

}
