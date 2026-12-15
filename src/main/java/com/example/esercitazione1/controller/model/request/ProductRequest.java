package com.example.esercitazione1.controller.model.request;

import lombok.Data;

@Data
public class ProductRequest {
    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;
}
