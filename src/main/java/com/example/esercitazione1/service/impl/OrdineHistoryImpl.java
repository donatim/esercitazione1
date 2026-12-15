package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.repository.OrdineHistoryRepository;
import com.example.esercitazione1.service.OrdineHistoryService;
import com.example.esercitazione1.service.dto.OrdineHistoryDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrdineHistoryImpl implements OrdineHistoryService {

    @Autowired
    private OrdineHistoryRepository ordineHistoryRepository;

    @Override
    public OrdineHistoryDTO getOrdineHistoryById(Long id) {
        return ordineHistoryRepository.findByOrdineId(id)
                .map(ordineHistory -> new OrdineHistoryDTO(
                        ordineHistory.getId(),
                        ordineHistory.getOrdineId(),
                        ordineHistory.getCodiceOrdine(),
                        ordineHistory.getUsername(),
                        ordineHistory.getOperazione(),
                        ordineHistory.getStatoPrecedente(),
                        ordineHistory.getStatoNuovo(),
                        ordineHistory.getDescrizione(),
                        ordineHistory.getTimestamp()
                ))
                .orElse(null);
    }
}
