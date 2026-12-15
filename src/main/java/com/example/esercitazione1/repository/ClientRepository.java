package com.example.esercitazione1.repository;

import com.example.esercitazione1.repository.model.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<ClientEntity, Long> {
}
