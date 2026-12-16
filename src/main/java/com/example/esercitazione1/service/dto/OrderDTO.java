package com.example.esercitazione1.service.dto;

import com.example.esercitazione1.repository.model.StatoEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private BigDecimal totale;
    private StatoEnum statoOrdine;
    private ClientDTO cliente;
    private List<RigaOrdineDTO> rigaOrdine;



}
