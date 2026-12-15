package com.example.esercitazione1.repository.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "clienti")
@NoArgsConstructor
@Data
public class ClientEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String email;
    private String telefono;
    private String indirizzo;
    private String citta;
    private String cap;
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private List<OrderEntity> ordini;
}
