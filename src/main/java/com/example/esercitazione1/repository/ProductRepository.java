package com.example.esercitazione1.repository;

import com.example.esercitazione1.repository.model.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
}
