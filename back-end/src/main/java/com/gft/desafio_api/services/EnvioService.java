package com.gft.desafio_api.services;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import org.springframework.stereotype.Service;

import com.gft.desafio_api.DTOs.EnvioRequest;
import com.gft.desafio_api.DTOs.EnvioResponse;
import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.ProductRequest;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.Envio;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.repositories.EnvioRepository;
import com.gft.desafio_api.DTOs.FreteResponse;

@Service
public class EnvioService {

    private static final Logger log = LoggerFactory.getLogger(EnvioService.class);

    private final EnvioRepository envioRepository;

    private final UserService userService;

    private final ViaCepService viaCepService;

    private final MelhorEnvioService melhorEnvioService;

    public EnvioService(EnvioRepository envioRepository, ViaCepService viaCepService, MelhorEnvioService melhorEnvioService, UserService userService) {
        this.envioRepository = envioRepository;
        this.viaCepService = viaCepService;
        this.melhorEnvioService = melhorEnvioService;
        this.userService = userService;
    }

    public EnvioResponse processarEnvio(EnvioRequest request) {
        log.info("Iniciando processamento de envio para o usuário ID: {}", request.getUserId());

        User user = userService.findById(request.getUserId());

        log.info("usuário encontrado: {}, endereço: {}", user.getName(), user.getEndereco());

        Envio novoEnvio = new Envio();
        novoEnvio.setUser(user);
        novoEnvio.setCepOrigem(request.getCepOrigem());
        novoEnvio.setCepDestino(request.getCepDestino());
        novoEnvio.setLarguraCaixa(request.getLarguraCaixa());
        novoEnvio.setAlturaCaixa(request.getAlturaCaixa());
        novoEnvio.setComprimentoCaixa(request.getComprimentoCaixa());

        var origem = viaCepService.buscarEnderecoPorCep(request.getCepOrigem());
        var destino = viaCepService.buscarEnderecoPorCep(request.getCepDestino());
        log.debug("Endereço ViaCep de Origem: {}", origem.getLocalidade());
        log.debug("Endereço ViaCep de destino: {}", destino.getLocalidade());

        if (origem == null || origem.getCep() == null || destino == null || destino.getCep() == null) {
            throw new RuntimeException("CEP inválido!");
        }

        MelhorEnvioRequest melhorEnvioRequest = new MelhorEnvioRequest();
        MelhorEnvioRequest.From from = new MelhorEnvioRequest.From(origem.getCep().replace("-", ""));
        MelhorEnvioRequest.To to = new MelhorEnvioRequest.To(destino.getCep().replace("-", ""));

        melhorEnvioRequest.setFrom(from);
        melhorEnvioRequest.setTo(to);
        melhorEnvioRequest.setProducts(List.of(
                new ProductRequest(
                        1.0,
                        request.getAlturaCaixa(),
                        request.getLarguraCaixa(),
                        request.getComprimentoCaixa())));
        log.debug("Requisição para Melhor Envio: {} produtos", melhorEnvioRequest.getProducts().size());

        var opcoes = melhorEnvioService.calcularFrete(melhorEnvioRequest);
        log.info("Resposta do Melhor Envio recebida com {} opções", opcoes.size());

        FreteResponse frete = new FreteResponse();
        opcoes.forEach(o -> {
            if (o.getName().toLowerCase().contains("pac")) {
                frete.setValorPAC(o.getPrice());
                frete.setPrazoPAC(o.getDeliveryTime());

                novoEnvio.setValorPac(o.getPrice());
                novoEnvio.setPrazoPac(o.getDeliveryTime());

            } else if (o.getName().toLowerCase().contains("sedex")) {
                frete.setValorSEDEX(o.getPrice());
                frete.setPrazoSEDEX(o.getDeliveryTime());

                novoEnvio.setValorSedex(o.getPrice());
                novoEnvio.setPrazoSedex(o.getDeliveryTime());
            }
        });
        log.debug("Frete consolidado: PAC={} ({}), SEDEX={} ({})", 
        frete.getValorPAC(), frete.getPrazoPAC(),
        frete.getValorSEDEX(), frete.getPrazoSEDEX());

            envioRepository.save(novoEnvio);
            log.info("Novo envio salvo no banco com ID: {}", novoEnvio.getId()); 

        EnvioResponse response = new EnvioResponse();
        response.setNomeRemetente(user.getName());
        response.setEndereco(user.getEndereco());
        response.setCepOrigem(request.getCepOrigem());
        response.setCepDestino(request.getCepDestino());
        response.setFrete(frete);
        response.setMensagem("Cálculo de frete realizado com sucesso");

        log.info("Cálculo de frete finalizado para o usuário: {}", user.getName());
        return response;
    }

    public Envio findById(Long id) {
        Optional<Envio> envio = this.envioRepository.findById(id);

        return envio.orElseThrow(() -> new ResourceNotFoundException("Envio não encontrado. ID: " + id));
    }

}
