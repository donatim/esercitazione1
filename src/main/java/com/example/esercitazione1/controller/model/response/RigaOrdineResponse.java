package com.example.esercitazione1.controller.model.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RigaOrdineResponse {
    private Long id;
    private ProductResponse prodotto;
    private Integer quantita;
    private BigDecimal prezzoUnitario;
    private BigDecimal totaleRiga;
}
