package com.gft.desafio_api.DTOs;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;

public class ViaCepResponse {

    @NotBlank
    private String cep;

    @NotBlank
    private String logradouro;

    private String complemento;

    private String unidade;

    @NotBlank
    private String bairro;

    @NotBlank
    private String localidade;

    @NotBlank
    private String uf;

    @NotBlank
    private String estado;

    @NotBlank
    private String regiao;

    private String ibge;

    private String gia;

    private String ddd;

    private String siafi;

    private Boolean erro;


    public ViaCepResponse() {
    }

    public String getCep() {
        return this.cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getLogradouro() {
        return this.logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getComplemento() {
        return this.complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getUnidade() {
        return this.unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public String getBairro() {
        return this.bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getLocalidade() {
        return this.localidade;
    }

    public void setLocalidade(String localidade) {
        this.localidade = localidade;
    }

    public String getUf() {
        return this.uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getEstado() {
        return this.estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getRegiao() {
        return this.regiao;
    }

    public void setRegiao(String regiao) {
        this.regiao = regiao;
    }

    public String getIbge() {
        return this.ibge;
    }

    public void setIbge(String ibge) {
        this.ibge = ibge;
    }

    public String getGia() {
        return this.gia;
    }

    public void setGia(String gia) {
        this.gia = gia;
    }

    public String getDdd() {
        return this.ddd;
    }

    public void setDdd(String ddd) {
        this.ddd = ddd;
    }

    public String getSiafi() {
        return this.siafi;
    }

    public void setSiafi(String siafi) {
        this.siafi = siafi;
    }

    public ViaCepResponse cep(String cep) {
        setCep(cep);
        return this;
    }

    public ViaCepResponse logradouro(String logradouro) {
        setLogradouro(logradouro);
        return this;
    }

    public ViaCepResponse complemento(String complemento) {
        setComplemento(complemento);
        return this;
    }

    public ViaCepResponse unidade(String unidade) {
        setUnidade(unidade);
        return this;
    }

    public ViaCepResponse bairro(String bairro) {
        setBairro(bairro);
        return this;
    }

    public ViaCepResponse localidade(String localidade) {
        setLocalidade(localidade);
        return this;
    }

    public ViaCepResponse uf(String uf) {
        setUf(uf);
        return this;
    }

    public ViaCepResponse estado(String estado) {
        setEstado(estado);
        return this;
    }

    public ViaCepResponse regiao(String regiao) {
        setRegiao(regiao);
        return this;
    }

    public ViaCepResponse ibge(String ibge) {
        setIbge(ibge);
        return this;
    }

    public ViaCepResponse gia(String gia) {
        setGia(gia);
        return this;
    }

    public ViaCepResponse ddd(String ddd) {
        setDdd(ddd);
        return this;
    }

    public ViaCepResponse siafi(String siafi) {
        setSiafi(siafi);
        return this;
    }

    public Boolean getErro() {
        return this.erro;
    }

    public void setErro(Boolean erro) {
        this.erro = erro;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof ViaCepResponse)) {
            return false;
        }
        ViaCepResponse viaCepResponse = (ViaCepResponse) o;
        return Objects.equals(cep, viaCepResponse.cep) && Objects.equals(logradouro, viaCepResponse.logradouro) && Objects.equals(complemento, viaCepResponse.complemento) && Objects.equals(unidade, viaCepResponse.unidade) && Objects.equals(bairro, viaCepResponse.bairro) && Objects.equals(localidade, viaCepResponse.localidade) && Objects.equals(uf, viaCepResponse.uf) && Objects.equals(estado, viaCepResponse.estado) && Objects.equals(regiao, viaCepResponse.regiao) && Objects.equals(ibge, viaCepResponse.ibge) && Objects.equals(gia, viaCepResponse.gia) && Objects.equals(ddd, viaCepResponse.ddd) && Objects.equals(siafi, viaCepResponse.siafi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cep, logradouro, complemento, unidade, bairro, localidade, uf, estado, regiao, ibge, gia, ddd, siafi);
    }

    @Override
    public String toString() {
        return "{" +
            " cep='" + getCep() + "'" +
            ", logradouro='" + getLogradouro() + "'" +
            ", complemento='" + getComplemento() + "'" +
            ", unidade='" + getUnidade() + "'" +
            ", bairro='" + getBairro() + "'" +
            ", localidade='" + getLocalidade() + "'" +
            ", uf='" + getUf() + "'" +
            ", estado='" + getEstado() + "'" +
            ", regiao='" + getRegiao() + "'" +
            ", ibge='" + getIbge() + "'" +
            ", gia='" + getGia() + "'" +
            ", ddd='" + getDdd() + "'" +
            ", siafi='" + getSiafi() + "'" +
            "}";
    }    

}
