package com.gft.desafio_api.DTOs;

import jakarta.validation.constraints.NotBlank;

public class EnvioResponse {

    @NotBlank
    private String nomeRemetente;

    @NotBlank
    private String endereco;

    @NotBlank
    private String cepOrigem;

    @NotBlank
    private String cepDestino;

    private FreteResponse frete;

    @NotBlank
    private String mensagem;

    public String getNomeRemetente() {
        return this.nomeRemetente;
    }

    public void setNomeRemetente(String nomeRemetente) {
        this.nomeRemetente = nomeRemetente;
    }

    public String getEndereco() {
        return this.endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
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

    public FreteResponse getFrete() {
        return this.frete;
    }

    public void setFrete(FreteResponse frete) {
        this.frete = frete;
    }

    public String getMensagem() {
        return this.mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

}
