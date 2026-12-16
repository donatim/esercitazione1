package com.example.esercitazione1.controller.model.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrdineHistoryResponse {
    private String id;
    private Long ordineId;
    private String codiceOrdine;
    private String username;
    private String operazione;
    private String statoPrecedente;
    private String statoNuovo;
    private String descrizione;
    private LocalDateTime timestamp;
}
