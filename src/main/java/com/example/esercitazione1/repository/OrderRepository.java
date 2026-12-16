package com.example.esercitazione1.repository;

import com.example.esercitazione1.repository.model.OrderEntity;
import com.example.esercitazione1.repository.model.StatoEnum;
import com.example.esercitazione1.service.dto.StaticsDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @EntityGraph(attributePaths = {"cliente", "rigaOrdine", "rigaOrdine.product"})
    Optional<OrderEntity> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"cliente", "rigaOrdine", "rigaOrdine.product"})
    List<OrderEntity> findAll();

    @EntityGraph(attributePaths = {"cliente", "rigaOrdine", "rigaOrdine.product"})
    List<OrderEntity> findAllByStatoOrdine(StatoEnum statoOrdine);

    @Query("SELECT new com.example.esercitazione1.service.dto.StaticsDTO(o.statoOrdine, COUNT(o)) " +
            "FROM OrderEntity o GROUP BY o.statoOrdine")
    List<StaticsDTO> countOrdersByStatoOrdine();

    @EntityGraph(attributePaths = {"cliente", "rigaOrdine", "rigaOrdine.product"})
    List<OrderEntity> findByClienteId(Long clienteId);
}
