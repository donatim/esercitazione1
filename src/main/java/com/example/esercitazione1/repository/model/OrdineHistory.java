package com.example.esercitazione1.repository.model;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ordine_history")
@Data
public class OrdineHistory {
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
