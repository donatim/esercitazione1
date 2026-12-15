package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.client.ExternalCapCheck;
import com.example.esercitazione1.controller.model.response.ExternalCapCheckResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalCapCheckService {

    private final ExternalCapCheck externalCapCheckClient;

    public boolean checkCap(String cap) {
        return externalCapCheckClient.checkCap(cap).getValido();
    }
}
