package com.gft.desafio_api.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.MelhorEnvioResponse;
import com.gft.desafio_api.services.MelhorEnvioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/melhorenvio")
public class MelhorEnvioController {

    private final MelhorEnvioService melhorEnvioService;

    public MelhorEnvioController(MelhorEnvioService melhorEnvioService) {
        this.melhorEnvioService = melhorEnvioService;
    }

    @PostMapping("/calcular")
    @Operation(summary = "Calcula o frete com a api Melhor Envio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cálculo realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (campos faltando)"),
            @ApiResponse(responseCode = "403", description = "Token inválido/expirado"),
            @ApiResponse(responseCode = "503", description = "Serviço indisponível"),
            @ApiResponse(responseCode = "500", description = "Erro inesperado")
    })
    public List<MelhorEnvioResponse> calcularFrete(@Valid @RequestBody MelhorEnvioRequest request) {
        return melhorEnvioService.calcularFrete(request);
    }
    

}
