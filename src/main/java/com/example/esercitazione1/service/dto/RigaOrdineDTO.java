package com.example.esercitazione1.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RigaOrdineDTO {
    private Long id;
    private ProductDTO prodotto;
    private Integer quantita;
    private Double prezzoUnitario;
    private Double totaleRiga;
    private OrderDTO ordine;
}
