package com.example.esercitazione1.controller.model.response;

import com.example.esercitazione1.repository.model.StatoEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private ClientResponse cliente;
    private List<RigaOrdineResponse> rigaOrdine;
    private BigDecimal totale;
    private StatoEnum statoOrdine;
}
