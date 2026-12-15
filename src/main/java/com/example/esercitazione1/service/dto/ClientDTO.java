package com.example.esercitazione1.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDTO {
    private Long id;
    private String nome;
    private String email;
    private String telefono;
    private String indirizzo;
    private String citta;
    private String cap;
    private List<OrderDTO> ordini;
}