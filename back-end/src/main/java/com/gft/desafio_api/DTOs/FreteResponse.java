package com.gft.desafio_api.DTOs;

import jakarta.validation.constraints.Positive;

public class FreteResponse {

        @Positive
        private Double valorPAC;

        @Positive
        private Integer prazoPAC;

        @Positive
        private Double valorSEDEX;

        @Positive
        private Integer prazoSEDEX;

        public Double getValorPAC() {
            return this.valorPAC;
        }

        public void setValorPAC(Double valorPAC) {
            this.valorPAC = valorPAC;
        }

        public Integer getPrazoPAC() {
            return this.prazoPAC;
        }

        public void setPrazoPAC(Integer prazoPAC) {
            this.prazoPAC = prazoPAC;
        }

        public Double getValorSEDEX() {
            return this.valorSEDEX;
        }

        public void setValorSEDEX(Double valorSEDEX) {
            this.valorSEDEX = valorSEDEX;
        }

        public Integer getPrazoSEDEX() {
            return this.prazoSEDEX;
        }

        public void setPrazoSEDEX(Integer prazoSEDEX) {
            this.prazoSEDEX = prazoSEDEX;
        }
    }
