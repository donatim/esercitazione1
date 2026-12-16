package com.example.esercitazione1.controller.model.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    @NotNull
    private Long clienteId;
    @NotEmpty
    private List<Prodotto> prodotti;
}
