package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.repository.OrdineHistoryRepository;
import com.example.esercitazione1.service.OrdineHistoryService;
import com.example.esercitazione1.service.dto.OrdineHistoryDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrdineHistoryImpl implements OrdineHistoryService {

    @Autowired
    private OrdineHistoryRepository ordineHistoryRepository;

    @Override
    public List<OrdineHistoryDTO> getOrdineHistoryById(Long id) {
        return ordineHistoryRepository.findByOrdineId(id);
    }
}
