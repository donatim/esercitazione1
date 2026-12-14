package com.example.esercitazione1.controller.model.request;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
public class OrderRequest {
    @NotBlank
    @Size(min = 2, max = 50)
    private String nomeCliente;
    @NotBlank
    @Size(min = 2, max = 50)
    private String cognomeCliente;
    @NotBlank
    @Email
    @Size(max = 100)
    private String emailCliente;
    @Pattern(regexp = "^[0-9+() -]{0,20}$")
    private String telefonoCliente;
    @NotBlank
    @Size(min = 5, max = 120)
    private String indirizzoSpedizione;
    @NotBlank
    @Size(min = 2, max = 50)
    private String cittaSpedizione;
    @NotBlank
    @Pattern(regexp = "^[0-9]{5}$", message = "Il CAP deve contenere 5 cifre")
    private String capSpedizione;
    @NotBlank
    @Size(min = 2, max = 80)
    private String prodotto;
    @NotNull
    @Min(1)
    @Max(100)
    private Integer quantita;
    @NotNull
    @Min(1)
    private Double prezzoUnitario;
}
