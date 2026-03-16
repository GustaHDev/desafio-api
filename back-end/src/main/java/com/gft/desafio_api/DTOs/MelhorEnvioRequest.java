package com.gft.desafio_api.DTOs;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class MelhorEnvioRequest {

    @Valid
    @NotNull(message = "O objeto 'from' é obrigatório")
    private From from;

    @Valid
    @NotNull(message = "O objeto 'to' é obrigatório")
    private To to;

    @Valid
    @NotNull(message = "O objeto 'products' é obrigatório")
    @NotEmpty(message = "A lista de produtos não pode estar vazia")
    private List<ProductRequest> products;

    public static class From {
        @NotBlank
        private String postal_code;

        public From(){}

        public From(String postal_code) {
            this.postal_code = postal_code;
        }

        public String getPostal_code() {
            return postal_code;
        }

        public void setPostal_code(String postal_code) {
            this.postal_code = postal_code;
        }
    }

    public static class To {
        @NotBlank
        private String postal_code;

        public To(){}

        public To(String postal_code) {
            this.postal_code = postal_code;
        }

        public String getPostal_code() {
            return postal_code;
        }

        public void setPostal_code(String postal_code) {
            this.postal_code = postal_code;
        }
    }

    public From getFrom() {
        return this.from;
    }

    public void setFrom(From from) {
        this.from = from;
    }

    public To getTo() {
        return this.to;
    }

    public void setTo(To to) {
        this.to = to;
    }

    public List<ProductRequest> getProducts() {
        return products;
    }

    public void setProducts(List<ProductRequest> products) {
        this.products = products;
    }

}
