package com.example.esercitazione1.controller.model.request;

import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

@Data
public class OrderRequest {
    @NotNull
    private Long clienteId;
    @NotEmpty
    private Map<Long, Integer> prodottiQuantita;
}
