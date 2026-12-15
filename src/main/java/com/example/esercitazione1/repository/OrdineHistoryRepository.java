package com.example.esercitazione1.repository;

import com.example.esercitazione1.repository.model.OrdineHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OrdineHistoryRepository extends MongoRepository<OrdineHistory, String> {
    Optional<OrdineHistory> findByOrdineId(Long ordineId);
}
