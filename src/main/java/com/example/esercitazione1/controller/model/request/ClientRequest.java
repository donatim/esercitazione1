package com.example.esercitazione1.controller.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class ClientRequest {

    @NotNull
    @Length(min = 2, max = 50)
    private String nome;
    @NotNull
    @Pattern(regexp="^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message="Email non valida")
    private String email;
    @Length(max = 20)
    private String telefono;
    @NotNull
    private String indirizzo;
    @NotNull
    private String citta;
    @NotNull
    @Length(min = 5, max = 5)
    private String cap;
}
