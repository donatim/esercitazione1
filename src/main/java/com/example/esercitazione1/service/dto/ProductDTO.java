package com.example.esercitazione1.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {
    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;
}
