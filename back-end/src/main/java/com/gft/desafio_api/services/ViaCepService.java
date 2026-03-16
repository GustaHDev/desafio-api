package com.gft.desafio_api.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import com.gft.desafio_api.DTOs.ViaCepResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;

@Service
public class ViaCepService {

    private String viaCepUrl;

    private final RestTemplate restTemplate;

    public ViaCepService(RestTemplate restTemplate, @Value("${viacep.api.url}") String viaCepUrl) {
        this.restTemplate = restTemplate;
        this.viaCepUrl = viaCepUrl;
    }

    public RestTemplate getRestTemplate(){
        return restTemplate;
    }

    public ViaCepResponse buscarEnderecoPorCep(String cep) {
        ViaCepResponse response;
        try {
            response = restTemplate.getForObject(viaCepUrl, ViaCepResponse.class, cep);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                throw new ResourceNotFoundException("Formato de CEP inválido: " + cep);
            }
            throw new ApiIntegrationException("Erro ao consultar o ViaCEP: " + e.getStatusCode(), e); //
        } catch (Exception e) {
            throw new ApiIntegrationException("Erro inesperado ao consultar o ViaCEP: " + e.getMessage());
        }
        if (response == null) {
            throw new ApiIntegrationException("Não foi possível obter resposta do ViaCEP");
        }
        if (Boolean.TRUE.equals(response.getErro())) {
            throw new ResourceNotFoundException("CEP não encontrado: " + cep);
        }
        return response;
    }

}
