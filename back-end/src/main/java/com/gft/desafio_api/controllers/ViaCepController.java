package com.gft.desafio_api.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gft.desafio_api.DTOs.ViaCepResponse;
import com.gft.desafio_api.services.ViaCepService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/viacep")
public class ViaCepController {

    private final ViaCepService viaCepService;

    public ViaCepController(ViaCepService viaCepService) {
        this.viaCepService = viaCepService;
    }

    @GetMapping("/{cep}")
    @Operation(summary = "Valida o cep com api ViaCEP")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cep válido"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "404", description = "CEP inválido"),
            @ApiResponse(responseCode = "503", description = "Serviço indisponível"),
            @ApiResponse(responseCode = "500", description = "Erro inesperado")
    })
    public ResponseEntity<ViaCepResponse> buscarPorCep(@PathVariable String cep) {
        ViaCepResponse endereco = viaCepService.buscarEnderecoPorCep(cep);
        return ResponseEntity.ok().body(endereco);
    }

}
