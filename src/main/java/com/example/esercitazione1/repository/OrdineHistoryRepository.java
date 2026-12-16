package com.example.esercitazione1.repository;

import com.example.esercitazione1.repository.model.OrdineHistory;
import com.example.esercitazione1.service.dto.OrdineHistoryDTO;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrdineHistoryRepository extends MongoRepository<OrdineHistory, String> {
    List<OrdineHistoryDTO> findByOrdineId(Long ordineId);
}
