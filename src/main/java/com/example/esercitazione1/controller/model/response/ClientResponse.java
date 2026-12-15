package com.example.esercitazione1.controller.model.response;

import lombok.Data;

@Data
public class ClientResponse {
    private Long id;
    private String nome;
    private String email;
    private String telefono;
    private String indirizzo;
    private String citta;
    private String cap;
}
