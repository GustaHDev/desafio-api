package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gft.desafio_api.DTOs.EnvioRequest;
import com.gft.desafio_api.DTOs.EnvioResponse;
import com.gft.desafio_api.DTOs.MelhorEnvioRequest;
import com.gft.desafio_api.DTOs.MelhorEnvioResponse;
import com.gft.desafio_api.DTOs.ViaCepResponse;
import com.gft.desafio_api.exceptions.ApiIntegrationException;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.Envio;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.repositories.EnvioRepository;

@ExtendWith(MockitoExtension.class)
public class EnvioServiceTest {

    @Mock
    private EnvioRepository envioRepository;

    @Mock
    private UserService userService;

    @Mock
    private ViaCepService viaCepService;

    @Mock
    private MelhorEnvioService melhorEnvioService;

    @InjectMocks
    private EnvioService envioService;

    @Test
    @DisplayName("Deve processar envio com sucesso")
    void processarEnvioCase1() {

        EnvioRequest request = new EnvioRequest();
        request.setUserId(1L);
        request.setCepOrigem("01001000");
        request.setCepDestino("20040030");
        request.setAlturaCaixa(10.0);
        request.setLarguraCaixa(15.0);
        request.setComprimentoCaixa(20.0);

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName("Usuário Teste");
        mockUser.setEndereco("Rua Fictícia, 123");
        when(userService.findById(1L)).thenReturn(mockUser);

        ViaCepResponse mockCepOrigem = new ViaCepResponse();
        mockCepOrigem.setCep("01001-000");
        mockCepOrigem.setLocalidade("São Paulo");
        when(viaCepService.buscarEnderecoPorCep("01001000")).thenReturn(mockCepOrigem);

        ViaCepResponse mockCepDestino = new ViaCepResponse();
        mockCepDestino.setCep("20040-030");
        mockCepDestino.setLocalidade("Rio de Janeiro");
        when(viaCepService.buscarEnderecoPorCep("20040030")).thenReturn(mockCepDestino);

        MelhorEnvioResponse opcaoPAC = new MelhorEnvioResponse();
        opcaoPAC.setName("PAC");
        opcaoPAC.setPrice(25.50);
        opcaoPAC.setDeliveryTime(7);

        MelhorEnvioResponse opcaoSEDEX = new MelhorEnvioResponse();
        opcaoSEDEX.setName("SEDEX");
        opcaoSEDEX.setPrice(45.80);
        opcaoSEDEX.setDeliveryTime(3);

        List<MelhorEnvioResponse> mockOpcoes = List.of(opcaoPAC, opcaoSEDEX);
        when(melhorEnvioService.calcularFrete(any(MelhorEnvioRequest.class))).thenReturn(mockOpcoes);

        when(envioRepository.save(any(Envio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EnvioResponse response = envioService.processarEnvio(request);

        assertNotNull(response);
        assertEquals("Usuário Teste", response.getNomeRemetente());
        assertEquals("Rua Fictícia, 123", response.getEndereco());
        assertEquals("01001000", response.getCepOrigem());
        assertEquals("20040030", response.getCepDestino());
        assertEquals("Cálculo de frete realizado com sucesso", response.getMensagem());

        assertNotNull(response.getFrete());
        assertEquals("25.5", response.getFrete().getValorPAC());
        assertEquals("7", response.getFrete().getPrazoPAC());
        assertEquals("45.8", response.getFrete().getValorSEDEX());
        assertEquals("3", response.getFrete().getPrazoSEDEX());

        ArgumentCaptor<Envio> envioCaptor = ArgumentCaptor.forClass(Envio.class);
        verify(envioRepository, times(1)).save(envioCaptor.capture());

        Envio envioSalvo = envioCaptor.getValue();
        assertEquals(mockUser, envioSalvo.getUser());
        assertEquals(25.50, envioSalvo.getValorPac());
        assertEquals(7, envioSalvo.getPrazoPac());
        assertEquals(45.80, envioSalvo.getValorSedex());
        assertEquals(3, envioSalvo.getPrazoSedex());
    }

    @Test
    @DisplayName("Deve retornar ResourceNotFoundException se o id não existir")
    void processarEnvioCase2() {

        EnvioRequest request = new EnvioRequest();
        request.setUserId(99L);
        request.setCepOrigem("01001000");
        request.setCepDestino("20040030");
        request.setAlturaCaixa(10.0);
        request.setLarguraCaixa(15.0);
        request.setComprimentoCaixa(20.0);

        when(userService.findById(99L)).thenThrow(new ResourceNotFoundException("Recurso não encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            envioService.processarEnvio(request);
        });
        verify(viaCepService, never()).buscarEnderecoPorCep(anyString());
        verify(melhorEnvioService, never()).calcularFrete(any(MelhorEnvioRequest.class));
        verify(envioRepository, never()).save(any(Envio.class));
    }

    @Test
    @DisplayName("Deve retornar ResourceNotFoundException quando não encontrar cep")
    void processarEnvioCase3() {

        EnvioRequest request = new EnvioRequest();
        request.setUserId(1L);
        request.setCepOrigem("12345678");
        request.setCepDestino("20040030");
        request.setAlturaCaixa(10.0);
        request.setLarguraCaixa(15.0);
        request.setComprimentoCaixa(20.0);

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName("Usuário Teste");
        mockUser.setEndereco("Rua Fictícia, 123");
        when(userService.findById(1L)).thenReturn(mockUser);

        ViaCepResponse mockCepOrigem = new ViaCepResponse();
        mockCepOrigem.setCep("12345-678");
        mockCepOrigem.setLocalidade("São Paulo");
        when(viaCepService.buscarEnderecoPorCep("12345678"))
                .thenThrow(new ResourceNotFoundException("Recurso não encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            envioService.processarEnvio(request);
        });
        verify(melhorEnvioService, never()).calcularFrete(any(MelhorEnvioRequest.class));
        verify(envioRepository, never()).save(any(Envio.class));

    }

    @Test
    @DisplayName("Deve retornar ApiIntegrationException quando api melhorenvio não estiver disponível")
    void processarEnvioCase4() {

        EnvioRequest request = new EnvioRequest();
        request.setUserId(1L);
        request.setCepOrigem("01001000");
        request.setCepDestino("20040030");
        request.setAlturaCaixa(10.0);
        request.setLarguraCaixa(15.0);
        request.setComprimentoCaixa(20.0);

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName("Usuário Teste");
        mockUser.setEndereco("Rua Fictícia, 123");
        when(userService.findById(1L)).thenReturn(mockUser);

        ViaCepResponse mockCepOrigem = new ViaCepResponse();
        mockCepOrigem.setCep("01001-000");
        mockCepOrigem.setLocalidade("São Paulo");
        when(viaCepService.buscarEnderecoPorCep("01001000")).thenReturn(mockCepOrigem);

        ViaCepResponse mockCepDestino = new ViaCepResponse();
        mockCepDestino.setCep("20040-030");
        mockCepDestino.setLocalidade("Rio de Janeiro");
        when(viaCepService.buscarEnderecoPorCep("20040030")).thenReturn(mockCepDestino);

        MelhorEnvioResponse opcaoPAC = new MelhorEnvioResponse();
        opcaoPAC.setName("PAC");
        opcaoPAC.setPrice(25.50);
        opcaoPAC.setDeliveryTime(7);

        MelhorEnvioResponse opcaoSEDEX = new MelhorEnvioResponse();
        opcaoSEDEX.setName("SEDEX");
        opcaoSEDEX.setPrice(45.80);
        opcaoSEDEX.setDeliveryTime(3);

        when(melhorEnvioService.calcularFrete(any(MelhorEnvioRequest.class)))
                .thenThrow(new ApiIntegrationException("Serviço indisponível"));

        assertThrows(ApiIntegrationException.class, () -> {
            envioService.processarEnvio(request);
        });
        verify(envioRepository, never()).save(any(Envio.class));

    }

    @Test
    @DisplayName("Deve encontrar envio com sucesso")
    void findByIdCase1() {
        Long id = 1L;

        Envio mockEnvio = new Envio();
        mockEnvio.setId(id);
        mockEnvio.setUser(new User());
        mockEnvio.setCepOrigem("01001000");
        mockEnvio.setCepDestino("20010010");
        mockEnvio.setLarguraCaixa(30D);
        mockEnvio.setAlturaCaixa(10D);
        mockEnvio.setComprimentoCaixa(20D);

        when(envioRepository.findById(id)).thenReturn(Optional.of(mockEnvio));

        Envio resultado = envioService.findById(id);

        assertNotNull(resultado);
        assertEquals(mockEnvio, resultado);
        verify(envioRepository, times(1)).findById(id);
    }

@Test
@DisplayName("Deve retornar ResourceNotFoundException quando não encontrar o id")
void findByIdCase2() {
    when(envioRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> {
        envioService.findById(99L);
    });
    verify(envioRepository, times(1)).findById(99L);
}

}