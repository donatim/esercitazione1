package com.example.esercitazione1.integration;

import com.example.esercitazione1.config.CurrentUserProvider;
import com.example.esercitazione1.repository.ClientRepository;
import com.example.esercitazione1.repository.OrderRepository;
import com.example.esercitazione1.repository.OrdineHistoryRepository;
import com.example.esercitazione1.repository.ProductRepository;
import com.example.esercitazione1.repository.model.OrderEntity;
import com.example.esercitazione1.service.ClientService;
import com.example.esercitazione1.service.OrderService;
import com.example.esercitazione1.service.ProductService;
import com.example.esercitazione1.service.dto.*;
import com.example.esercitazione1.service.impl.ExternalCapCheckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest(webEnvironment =  SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureTestRestTemplate
class PersistenceIntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16")
                    .withDatabaseName("postgres-flyway")
                    .withUsername("admin")
                    .withPassword("password");

    @ServiceConnection
    static final MongoDBContainer mongo =
            new MongoDBContainer("mongo:8");

    static {
        postgres.start();
        mongo.start();
    }

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.mongodb.uri", mongo::getConnectionString);
        registry.add("spring.data.mongodb.uri", mongo::getConnectionString);
        registry.add("app.jwt.secret", () -> "YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXoxMjM0NTY=");
        registry.add("app.jwt.issuer", () -> "spring-course");
    }

    @Autowired
    private ClientService clientService;
    @Autowired
    private ProductService productService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrdineHistoryRepository historyRepository;

    @MockitoBean
    private CurrentUserProvider currentUser;
    @MockitoBean
    private ExternalCapCheckService externalCapCheckService;

    @Test
    @Transactional
    void persist_MongoHistory_relation_Test() {
        when(currentUser.requireUsername()).thenReturn("test-user");
        when(externalCapCheckService.checkCap("00100")).thenReturn(true);

        ClientDTO clientInput = new ClientDTO();
        clientInput.setNome("Mario Rossi");
        clientInput.setEmail("mario@example.com");
        clientInput.setTelefono("1234567890");
        clientInput.setIndirizzo("Via Roma 1");
        clientInput.setCitta("Roma");
        clientInput.setCap("00100");
        ClientDTO client = clientService.createClient(clientInput);

        ProductDTO firstProduct = createProduct("P-001", "Libro", BigDecimal.valueOf(12.5));
        ProductDTO secondProduct = createProduct("P-002", "Penna", BigDecimal.valueOf(2.0));

        OrderDTO orderInput = new OrderDTO();
        ClientDTO orderClient = new ClientDTO();
        orderClient.setId(client.getId());
        orderInput.setCliente(orderClient);
        orderInput.setRigaOrdine(List.of(
                createRigaOrdine(firstProduct.getId(), 2),
                createRigaOrdine(secondProduct.getId(), 3)));
        OrderDTO createdOrder = orderService.createOrder(orderInput);

        Optional<OrderEntity> fetched = orderRepository.findWithDetailsById(createdOrder.getId());
        assertTrue(fetched.isPresent());
        OrderEntity persistedOrder = fetched.orElseThrow();
        assertEquals(client.getId(), persistedOrder.getCliente().getId());
        assertEquals(2, persistedOrder.getRigaOrdine().size());
        assertEquals(31.0, persistedOrder.getTotale().doubleValue());
        assertEquals(31.0, createdOrder.getTotale().doubleValue());
        assertEquals("Libro", createdOrder.getRigaOrdine().get(0).getProdotto().getNome());
        assertEquals("Penna", createdOrder.getRigaOrdine().get(1).getProdotto().getNome());
        assertEquals(2, productRepository.count());
        assertEquals(1, clientRepository.count());
        assertEquals(client.getId(), clientRepository.findById(client.getId()).orElseThrow().getId());

        OrdineHistoryDTO history = historyRepository.findByOrdineId(createdOrder.getId()).getFirst();
        assertEquals(createdOrder.getId(), history.getOrdineId());
        assertEquals("CREAZIONE", history.getOperazione());
        assertEquals("RICEVUTO", history.getStatoNuovo());
        assertNotNull(history.getTimestamp());
    }

    private ProductDTO createProduct(String code, String name, BigDecimal price) {
        ProductDTO product = new ProductDTO();
        product.setCodice(code);
        product.setNome(name);
        product.setDescrizione(name);
        product.setPrezzo(price);
        product.setDisponibile(true);
        return productService.createProduct(product);
    }

    private static RigaOrdineDTO createRigaOrdine(Long productId, int quantity) {
        ProductDTO product = new ProductDTO();
        product.setId(productId);
        RigaOrdineDTO line = new RigaOrdineDTO();
        line.setProdotto(product);
        line.setQuantita(quantity);
        return line;
    }
}
