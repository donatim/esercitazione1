package com.example.esercitazione1.service;

import com.example.esercitazione1.service.dto.OrdineHistoryDTO;

import java.util.List;

public interface OrdineHistoryService {
    List<OrdineHistoryDTO> getOrdineHistoryById(Long id);
}
