package com.example.esercitazione1.controller.model.response;

import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;
}
