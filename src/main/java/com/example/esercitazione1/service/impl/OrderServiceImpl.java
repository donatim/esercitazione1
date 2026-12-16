package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.config.CurrentUserProvider;
import com.example.esercitazione1.exception.InvalidOrderStatusTransitionException;
import com.example.esercitazione1.exception.ClientNotFoundException;
import com.example.esercitazione1.exception.OrderNotFoundException;
import com.example.esercitazione1.exception.ProductNotFoundException;
import com.example.esercitazione1.repository.ClientRepository;
import com.example.esercitazione1.repository.OrderRepository;
import com.example.esercitazione1.repository.OrdineHistoryRepository;
import com.example.esercitazione1.repository.ProductRepository;
import com.example.esercitazione1.repository.model.*;
import com.example.esercitazione1.service.OrderService;
import com.example.esercitazione1.service.dto.OrderDTO;
import com.example.esercitazione1.service.dto.StaticsDTO;
import com.example.esercitazione1.service.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrdineHistoryRepository ordineHistoryRepository;

    private final CurrentUserProvider currentUser;


    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        if (orderDTO == null || orderDTO.getCliente() == null || orderDTO.getCliente().getId() == null
                || orderDTO.getRigaOrdine() == null || orderDTO.getRigaOrdine().isEmpty()) {
            throw new IllegalArgumentException("Cliente e righe ordine sono obbligatori.");
        }

        ClientEntity cliente = clientRepository.findById(orderDTO.getCliente().getId())
                .orElseThrow(ClientNotFoundException::new);

        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setCodiceOrdine(UUID.randomUUID().toString().substring(0, 30));
        orderEntity.setStatoOrdine(StatoEnum.RICEVUTO);
        orderEntity.setDataOrdine(LocalDateTime.now());
        orderEntity.setCliente(cliente);

        List<RigaOrdineEntity> righeOrdine = new ArrayList<>();
        BigDecimal totaleOrdine = BigDecimal.valueOf(0);
        for (var rigaDTO : orderDTO.getRigaOrdine()) {
            if (rigaDTO == null || rigaDTO.getProdotto() == null || rigaDTO.getProdotto().getId() == null
                    || rigaDTO.getQuantita() == null || rigaDTO.getQuantita() <= 0) {
                throw new IllegalArgumentException("Prodotto e quantità valida sono obbligatori per ogni riga.");
            }

            ProductEntity prodotto = productRepository.findById(rigaDTO.getProdotto().getId())
                    .orElseThrow(ProductNotFoundException::new);
            if(Boolean.FALSE.equals(prodotto.getDisponibile()))
                throw new IllegalArgumentException("Il prodotto con ID " + prodotto.getId() + " non è disponibile.");
            BigDecimal totaleRiga = prodotto.getPrezzo().multiply(BigDecimal.valueOf(rigaDTO.getQuantita()));

            RigaOrdineEntity rigaOrdine = new RigaOrdineEntity();
            rigaOrdine.setProduct(prodotto);
            if(rigaDTO.getQuantita() <= 0 || rigaDTO.getQuantita() > 999) {
                throw new IllegalArgumentException("La quantità deve essere compresa tra 1 e 999.");
            }
            rigaOrdine.setQuantita(rigaDTO.getQuantita());
            rigaOrdine.setPrezzoUnitario(prodotto.getPrezzo());
            rigaOrdine.setTotaleRiga(totaleRiga);
            rigaOrdine.setOrdine(orderEntity);
            righeOrdine.add(rigaOrdine);
            totaleOrdine = totaleOrdine.add(totaleRiga);
        }

        orderEntity.setRigaOrdine(righeOrdine);
        orderEntity.setTotale(totaleOrdine);
        OrderEntity savedOrder = orderRepository.save(orderEntity);

        /* ORDINE HISTORY */
        OrdineHistory ordineHistory = new OrdineHistory();
        ordineHistory.setOrdineId(savedOrder.getId());
        ordineHistory.setCodiceOrdine(savedOrder.getCodiceOrdine());
        ordineHistory.setUsername(currentUser.requireUsername());
        ordineHistory.setOperazione("CREAZIONE");
        ordineHistory.setStatoNuovo(savedOrder.getStatoOrdine().toString());
        ordineHistory.setDescrizione("Ordine creato con stato RICEVUTO");
        ordineHistory.setTimestamp(LocalDateTime.now());

        ordineHistoryRepository.save(ordineHistory);
        return orderMapper.toDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        return orderRepository.findWithDetailsById(id)
                .map(orderMapper::toDTO)
                .orElseThrow(OrderNotFoundException::new);
    }

    @Override
    public List<OrderDTO> getAllOrders(StatoEnum statoOrdine) {
        if (statoOrdine != null) {
            return orderRepository.findAllByStatoOrdine(statoOrdine)
                    .stream()
                    .map(orderMapper::toDTO)
                    .toList();
        } else {
            return orderRepository.findAll()
                    .stream()
                    .map(orderMapper::toDTO)
                    .toList();
        }
    }

    @Override
    public OrderDTO updateStatus(Long id, StatoEnum statoOrdine) {
        OrderEntity orderEntity = orderRepository.findById(id)
                .orElseThrow(OrderNotFoundException::new);
        if (!isValidTransition(orderEntity.getStatoOrdine(), statoOrdine)) {
            throw new InvalidOrderStatusTransitionException();
        }
        /* ORDINE HISTORY */
        OrdineHistory ordineHistory = new OrdineHistory();
        ordineHistory.setOrdineId(orderEntity.getId());
        ordineHistory.setCodiceOrdine(orderEntity.getCodiceOrdine());
        ordineHistory.setUsername(currentUser.requireUsername());
        if (statoOrdine.equals(StatoEnum.ANNULLATO)) {
            ordineHistory.setOperazione("ANNULLAMENTO");
        } else {
            ordineHistory.setOperazione("CAMBIO_STATO");
        }
        ordineHistory.setStatoPrecedente(orderEntity.getStatoOrdine().toString());
        ordineHistory.setStatoNuovo(statoOrdine.toString());
        ordineHistory.setDescrizione("Stato dell'ordine aggiornato");
        ordineHistory.setTimestamp(LocalDateTime.now());
        ordineHistoryRepository.save(ordineHistory);

        orderEntity.setStatoOrdine(statoOrdine);
        return orderMapper.toDTO(orderRepository.save(orderEntity));
    }

    private boolean isValidTransition(StatoEnum currentStatus, StatoEnum newStatus) {
        if (newStatus == null) {
            return false;
        }
        if (currentStatus == StatoEnum.RICEVUTO) {
            return newStatus == StatoEnum.IN_LAVORAZIONE || newStatus == StatoEnum.ANNULLATO;
        }
        if (currentStatus == StatoEnum.IN_LAVORAZIONE) {
            return newStatus == StatoEnum.SPEDITO || newStatus == StatoEnum.ANNULLATO;
        }
        return false;
    }

    @Override
    public List<StaticsDTO> getOrderStatistics() {
        return orderRepository.countOrdersByStatoOrdine();
    }

    @Override
    public List<OrderDTO> getOrdersByClienteId(Long clienteId) {
        return orderRepository.findByClienteId(clienteId)
                .stream()
                .map(orderMapper::toDTO)
                .toList();
    }
}
