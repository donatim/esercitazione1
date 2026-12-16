package com.example.esercitazione1.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RigaOrdineDTO {
    private Long id;
    private ProductDTO prodotto;
    private Integer quantita;
    private BigDecimal prezzoUnitario;
    private BigDecimal totaleRiga;
    private OrderDTO ordine;
}
