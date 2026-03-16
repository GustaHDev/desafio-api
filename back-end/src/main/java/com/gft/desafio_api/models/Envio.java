package com.gft.desafio_api.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

@Entity
@Table(name = "envios")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ID do usuário é obrigatório")
    private User user;

    @Column(name = "cep_origem", nullable = false, length = 8)
    @NotBlank(message = "CEP de origem é obrigatório")
    @Pattern(regexp = "[0-9]{8}", message = "CEP de origem deve ter 8 números (sem hífen)")
    private String cepOrigem;

    @Column(name = "cep_destino", nullable = false, length = 8)
    @NotBlank(message = "CEP de destino é obrigatório")
    @Pattern(regexp = "[0-9]{8}", message = "CEP de destino deve ter 8 números (sem hífen)")
    private String cepDestino;

    @Column(name = "largura_caixa", nullable = false)
    @NotNull(message = "Largura é obrigatória")
    @Positive(message = "A largura deve ser um valor positivo")
    private Double larguraCaixa;

    @Column(name = "altura_caixa", nullable = false)
    @NotNull(message = "Altura é obrigatória")
    @Positive(message = "A altura deve ser um valor positivo")
    private Double alturaCaixa;

    @Column(name = "comprimento_caixa", nullable = false)
    @NotNull(message = "Comprimento é obrigatório")
    @Positive(message = "Comprimento deve ser um valor positivo")
    private Double comprimentoCaixa;

    @Column(name = "valor_pac")
    private Double valorPAC;

    @Column(name = "prazo_pac")
    private Integer prazoPAC;

    @Column(name = "valor_sedex")
    private Double valorSEDEX;

    @Column(name = "prazo_sedex")
    private Integer prazoSEDEX;

    public Envio() {
    }

    public Envio(Long id, User user, String cepOrigem, String cepDestino, Double larguraCaixa, Double alturaCaixa,
            Double comprimentoCaixa, Double valorPAC, Integer prazoPAC, Double valorSEDEX, Integer prazoSEDEX) {
        this.id = id;
        this.user = user;
        this.cepOrigem = cepOrigem;
        this.cepDestino = cepDestino;
        this.larguraCaixa = larguraCaixa;
        this.alturaCaixa = alturaCaixa;
        this.comprimentoCaixa = comprimentoCaixa;
        this.valorPAC = valorPAC;
        this.prazoPAC = prazoPAC;
        this.valorSEDEX = valorSEDEX;
        this.prazoSEDEX = prazoSEDEX;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Double getValorPac() {
        return this.valorPAC;
    }

    public void setValorPac(Double valorPAC) {
        this.valorPAC = valorPAC;
    }

    public Double getValorSedex() {
        return this.valorSEDEX;
    }

    public void setValorSedex(Double valorSEDEX) {
        this.valorSEDEX = valorSEDEX;
    }

    public Integer getPrazoPac() {
        return this.prazoPAC;
    }

    public void setPrazoPac(Integer prazoPAC) {
        this.prazoPAC = prazoPAC;
    }

    public Integer getPrazoSedex() {
        return this.prazoSEDEX;
    }

    public void setPrazoSedex(Integer prazoSEDEX) {
        this.prazoSEDEX = prazoSEDEX;
    }

    public Envio id(Long id) {
        setId(id);
        return this;
    }

    public Envio user(User user) {
        setUser(user);
        return this;
    }

    public Envio cepOrigem(String cepOrigem) {
        setCepOrigem(cepOrigem);
        return this;
    }

    public Envio cepDestino(String cepDestino) {
        setCepDestino(cepDestino);
        return this;
    }

    public Envio larguraCaixa(Double larguraCaixa) {
        setLarguraCaixa(larguraCaixa);
        return this;
    }

    public Envio alturaCaixa(Double alturaCaixa) {
        setAlturaCaixa(alturaCaixa);
        return this;
    }

    public Envio comprimentoCaixa(Double comprimentoCaixa) {
        setComprimentoCaixa(comprimentoCaixa);
        return this;
    }

    public Envio valorPac(Double valorPAC) {
        setValorPac(valorPAC);
        return this;
    }

    public Envio valorSedex(Double valorSEDEX) {
        setValorSedex(valorSEDEX);
        return this;
    }

    public Envio prazoPac(Integer prazoPAC) {
        setPrazoPac(prazoPAC);
        return this;
    }

    public Envio prazoSedex(Integer prazoSEDEX) {
        setPrazoSedex(prazoSEDEX);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Envio)) {
            return false;
        }
        Envio envio = (Envio) o;
        return Objects.equals(id, envio.id) && Objects.equals(user, envio.user)
                && Objects.equals(cepOrigem, envio.cepOrigem) && Objects.equals(cepDestino, envio.cepDestino)
                && Objects.equals(larguraCaixa, envio.larguraCaixa) && Objects.equals(alturaCaixa, envio.alturaCaixa)
                && Objects.equals(comprimentoCaixa, envio.comprimentoCaixa)
                && Objects.equals(valorPAC, envio.valorPAC)
                && Objects.equals(valorSEDEX, envio.valorSEDEX)
                && Objects.equals(prazoPAC, envio.prazoPAC)
                && Objects.equals(prazoSEDEX, envio.prazoSEDEX);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, cepOrigem, cepDestino, larguraCaixa, alturaCaixa, comprimentoCaixa, valorPAC, valorSEDEX, prazoPAC, prazoSEDEX);
    }

    @Override
    public String toString() {
        return "{" +
                " id='" + getId() + "'" +
                ", user='" + getUser() + "'" +
                ", cepOrigem='" + getCepOrigem() + "'" +
                ", cepDestino='" + getCepDestino() + "'" +
                ", larguraCaixa='" + getLarguraCaixa() + "'" +
                ", alturaCaixa='" + getAlturaCaixa() + "'" +
                ", comprimentoCaixa='" + getComprimentoCaixa() + "'" +
                ", valorPAC='" + getValorPac() + "'" +
                ", valorSEDEX='" + getValorSedex() + "'" +
                ", prazoPAC='" + getPrazoPac() + "'" +
                ", prazoSEDEX='" + getPrazoSedex() + "'" +
                "}";
    }

}