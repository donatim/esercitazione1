package com.example.esercitazione1.repository.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ordini")
@Data
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private BigDecimal totale;
    @Enumerated(EnumType.STRING)
    private StatoEnum statoOrdine;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClientEntity cliente;
    @OneToMany(mappedBy = "ordine", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RigaOrdineEntity> rigaOrdine;



}
