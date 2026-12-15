package com.example.esercitazione1.controller.model.response;

import lombok.Data;

@Data
public class ExternalCapCheckResponse {
    private String cap;
    private String comune;
    private Boolean valido;
}
