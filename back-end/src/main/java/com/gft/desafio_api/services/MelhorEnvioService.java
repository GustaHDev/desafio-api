package com.gft.desafio_api.services;

import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.MelhorEnvioResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class MelhorEnvioService {

    private String apiUrl;

    private String apiToken;

    private final RestTemplate restTemplate;

    public MelhorEnvioService(RestTemplate restTemplate, 
    @Value("${melhorenvio.api.url}") String apiUrl, 
    @Value("${melhorenvio.api.token}") String apiToken) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.apiToken = apiToken;
    }

    public RestTemplate getRestTemplate() {
        return restTemplate;
    }

    public List<MelhorEnvioResponse> calcularFrete(MelhorEnvioRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiToken);
        headers.add("Accept", "application/json");
        headers.add("User-Agent", "EnvioRapido (ghsilva361@gmail.com)");
        
        HttpEntity<MelhorEnvioRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<MelhorEnvioResponse[]> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    MelhorEnvioResponse[].class);

            return Arrays.asList(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            throw new ApiIntegrationException("Erro ao consultar a API do Melhor Envio: " + e.getMessage(), e);
        }
    }
}
