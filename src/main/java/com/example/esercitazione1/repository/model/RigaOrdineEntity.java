package com.example.esercitazione1.repository.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "riga_ordini")
@Data
public class RigaOrdineEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prodotto_id")
    private ProductEntity product;
    private Integer quantita;
    private BigDecimal prezzoUnitario;
    private BigDecimal totaleRiga;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordine_id")
    private OrderEntity ordine;


}
