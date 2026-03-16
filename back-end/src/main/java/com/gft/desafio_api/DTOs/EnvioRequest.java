package com.gft.desafio_api.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class EnvioRequest {

    @NotNull(message = "ID do usuário é obrigatório")
    private Long userId;

    @NotBlank(message = "CEP de origem é obrigatório")
    @Pattern(regexp = "[0-9]{8}", message = "CEP de origem deve ter 8 números (sem hífen)")
    private String cepOrigem;

    @NotBlank(message = "CEP de destino é obrigatório")
    @Pattern(regexp = "[0-9]{8}", message = "CEP de destino deve ter 8 números (sem hífen)")
    private String cepDestino;

    @NotNull(message = "Largura é obrigatória")
    @Positive(message = "A largura deve ser um valor positivo")
    private Double larguraCaixa;

    @NotNull(message = "Altura é obrigatória")
    @Positive
    private Double alturaCaixa;

    @NotNull(message = "Comprimento é obrigatório")
    @Positive
    private Double comprimentoCaixa;

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCepOrigem() {
        return this.cepOrigem;
    }

    public void setCepOrigem(String cepOrigem) {
        this.cepOrigem = cepOrigem;
    }

    public String getCepDestino() {
        return this.cepDestino;
    }

    public void setCepDestino(String cepDestino) {
        this.cepDestino = cepDestino;
    }

    public Double getLarguraCaixa() {
        return this.larguraCaixa;
    }

    public void setLarguraCaixa(Double larguraCaixa) {
        this.larguraCaixa = larguraCaixa;
    }

    public Double getAlturaCaixa() {
        return this.alturaCaixa;
    }

    public void setAlturaCaixa(Double alturaCaixa) {
        this.alturaCaixa = alturaCaixa;
    }

    public Double getComprimentoCaixa() {
        return this.comprimentoCaixa;
    }

    public void setComprimentoCaixa(Double comprimentoCaixa) {
        this.comprimentoCaixa = comprimentoCaixa;
    }
}