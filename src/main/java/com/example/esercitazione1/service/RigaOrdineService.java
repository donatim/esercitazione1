package com.example.esercitazione1.service;

import com.example.esercitazione1.service.dto.RigaOrdineDTO;

import java.util.Map;

public interface RigaOrdineService {
    RigaOrdineDTO createRigaOrdine(RigaOrdineDTO rigaOrdineDTO);
    RigaOrdineDTO getRigaOrdine(Long id);
    RigaOrdineDTO updateRigaOrdine(Long id, RigaOrdineDTO rigaOrdineDTO);
    void deleteRigaOrdine(Long id);
    boolean checkDisponibilita(Map<Long, Integer> prodottiQuantita);
}
