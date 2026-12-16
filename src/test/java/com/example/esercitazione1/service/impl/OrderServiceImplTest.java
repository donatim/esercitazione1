package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.config.CurrentUserProvider;
import com.example.esercitazione1.exception.InvalidOrderStatusTransitionException;
import com.example.esercitazione1.exception.OrderNotFoundException;
import com.example.esercitazione1.exception.ProductNotFoundException;
import com.example.esercitazione1.repository.ClientRepository;
import com.example.esercitazione1.repository.OrderRepository;
import com.example.esercitazione1.repository.OrdineHistoryRepository;
import com.example.esercitazione1.repository.ProductRepository;
import com.example.esercitazione1.repository.model.*;
import com.example.esercitazione1.service.dto.ClientDTO;
import com.example.esercitazione1.service.dto.OrderDTO;
import com.example.esercitazione1.service.dto.ProductDTO;
import com.example.esercitazione1.service.dto.RigaOrdineDTO;
import com.example.esercitazione1.service.mapper.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrdineHistoryRepository ordineHistoryRepository;
    @Mock
    private CurrentUserProvider currentUser;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(currentUser);
        ReflectionTestUtils.setField(orderService, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(orderService, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(orderService, "clientRepository", clientRepository);
        ReflectionTestUtils.setField(orderService, "productRepository", productRepository);
        ReflectionTestUtils.setField(orderService, "ordineHistoryRepository", ordineHistoryRepository);
    }

    @Test
    void createOrderAndTotal() {
        ClientEntity client = client();
        ProductEntity pc = product(2L, "12.50", true);
        ProductEntity tablet = product(3L, "5.00", true);
        OrderDTO expected = new OrderDTO();

        when(clientRepository.findById(7L)).thenReturn(Optional.of(client));
        when(productRepository.findById(2L)).thenReturn(Optional.of(pc));
        when(productRepository.findById(3L)).thenReturn(Optional.of(tablet));
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity saved = invocation.getArgument(0);
            saved.setId(5L);
            saved.setCodiceOrdine(UUID.randomUUID().toString().substring(0, 30));
            return saved;
        });
        when(currentUser.requireUsername()).thenReturn("user1");
        when(orderMapper.toDTO(any(OrderEntity.class))).thenReturn(expected);

        OrderDTO result = orderService.createOrder(order(line(2L, 2), line(3L, 3)));

        ArgumentCaptor<OrderEntity> orderCaptor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository).save(orderCaptor.capture());
        OrderEntity saved = orderCaptor.getValue();
        assertSame(expected, result);
        assertEquals(new BigDecimal("40.00"), saved.getTotale());
        assertEquals(StatoEnum.RICEVUTO, saved.getStatoOrdine());
        assertEquals(new BigDecimal("25.00"), saved.getRigaOrdine().get(0).getTotaleRiga());
        assertEquals(new BigDecimal("15.00"), saved.getRigaOrdine().get(1).getTotaleRiga());

        ArgumentCaptor<OrdineHistory> historyCaptor = ArgumentCaptor.forClass(OrdineHistory.class);
        verify(ordineHistoryRepository).save(historyCaptor.capture());
        OrdineHistory history = historyCaptor.getValue();
        assertEquals("user1", history.getUsername());
        assertEquals("CREAZIONE", history.getOperazione());
        assertEquals("RICEVUTO", history.getStatoNuovo());
    }

    @Test
    void createOrderWhenProductDoesNotExist() {
        when(clientRepository.findById(7L)).thenReturn(Optional.of(client()));
        when(productRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> orderService.createOrder(order(line(2L, 1))));

        verifyNoInteractions(orderRepository, ordineHistoryRepository);
    }

    @Test
    void getOrderById() {
        OrderEntity entity = new OrderEntity();
        OrderDTO expected = new OrderDTO();
        when(orderRepository.findWithDetailsById(5L)).thenReturn(Optional.of(entity));
        when(orderMapper.toDTO(entity)).thenReturn(expected);

        assertSame(expected, orderService.getOrderById(5L));
    }

    @Test
    void getOrderByIdWhenOrderDoesNotExist() {
        when(orderRepository.findWithDetailsById(5L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(5L));
    }

    @Test
    void updateStatusRejectsDisallowedTransition() {
        OrderEntity entity = new OrderEntity();
        entity.setStatoOrdine(StatoEnum.RICEVUTO);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(entity));

        assertThrows(InvalidOrderStatusTransitionException.class,
                () -> orderService.updateStatus(5L, StatoEnum.SPEDITO));

        verifyNoInteractions(ordineHistoryRepository);
    }

    @Test
    void getOrdersByClient() {
        OrderEntity entity = new OrderEntity();
        OrderDTO expected = new OrderDTO();
        when(orderRepository.findByClienteId(7L)).thenReturn(List.of(entity));
        when(orderMapper.toDTO(entity)).thenReturn(expected);

        assertEquals(List.of(expected), orderService.getOrdersByClienteId(7L));
    }

    private static ClientEntity client() {
        ClientEntity client = new ClientEntity();
        client.setId(7L);
        return client;
    }

    private static OrderDTO order(RigaOrdineDTO... lines) {
        OrderDTO order = new OrderDTO();
        ClientDTO client = new ClientDTO();
        client.setId(7L);
        order.setCliente(client);
        order.setRigaOrdine(List.of(lines));
        return order;
    }

    private static RigaOrdineDTO line(Long productId, int quantity) {
        ProductDTO product = new ProductDTO();
        product.setId(productId);
        RigaOrdineDTO line = new RigaOrdineDTO();
        line.setProdotto(product);
        line.setQuantita(quantity);
        return line;
    }

    private static ProductEntity product(Long id, String price, boolean available) {
        ProductEntity product = new ProductEntity();
        product.setId(id);
        product.setPrezzo(new BigDecimal(price));
        product.setDisponibile(available);
        return product;
    }
}
