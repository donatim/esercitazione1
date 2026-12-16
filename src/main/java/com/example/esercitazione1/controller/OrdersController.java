package com.example.esercitazione1.controller;

import com.example.esercitazione1.controller.model.request.OrderRequest;
import com.example.esercitazione1.controller.model.response.OrderResponse;
import com.example.esercitazione1.controller.model.response.OrdineHistoryResponse;
import com.example.esercitazione1.repository.model.StatoEnum;
import com.example.esercitazione1.service.OrderService;
import com.example.esercitazione1.service.OrdineHistoryService;
import com.example.esercitazione1.service.dto.*;
import com.example.esercitazione1.service.mapper.OrderMapper;
import com.example.esercitazione1.service.mapper.OrdineHistoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@Validated
public class OrdersController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrdineHistoryService ordineHistoryService;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrdineHistoryMapper historyMapper;

    @PostMapping("/user/ordini")
    @Operation(summary = "Crea un nuovo ordine", description = "Crea un nuovo ordine con i dettagli forniti nel corpo della richiesta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ordine creato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class), examples = @ExampleObject(value = "{\"clienteId\": 1,\"prodotti\": [{ \"prodottoId\": 1, \"quantita\": 2 },{ \"prodottoId\": 2, \"quantita\": 1 }]}"))),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Errore interno del server", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        log.info("Creating order with request: {}", orderRequest);
        ClientDTO cliente = new ClientDTO();
        cliente.setId(orderRequest.getClienteId());

        List<RigaOrdineDTO> righeOrdine = orderRequest.getProdotti().stream()
                .map(entry -> {
                    ProductDTO prodotto = new ProductDTO();
                    prodotto.setId(entry.getProdottoId());
                    RigaOrdineDTO riga = new RigaOrdineDTO();
                    riga.setProdotto(prodotto);
                    riga.setQuantita(entry.getQuantita());
                    return riga;
                })
                .toList();

        OrderDTO orderDto = new OrderDTO();
        orderDto.setCliente(cliente);
        orderDto.setRigaOrdine(righeOrdine);
        OrderResponse orderResponse = orderMapper.toResponse(orderService.createOrder(orderDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
    }

    @GetMapping("/admin/ordini/{id}")
    @Operation(summary = "Recupera un ordine per ID", description = "Recupera i dettagli di un ordine specifico utilizzando l'ID dell'ordine.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ordine recuperato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class), examples = @ExampleObject(value = "{ \"id\": 10,\"codiceOrdine\": \"ORD-2026-0010\",\"dataOrdine\": \"2026-11-19T10:30:00\",cliente\": { \"id\": 1, \"nome\": \"Mario\", \"cognome\": \"Rossi\" },\"prodotti\": [{ \"prodottoId\": 1, \"nome\": \"Notebook\", \"quantita\": 2, \"prezzoUnitario\": 899.90, \"totaleRiga\": 1799.80 },{ \"prodottoId\": 2, \"nome\": \"Mouse\", \"quantita\": 1, \"prezzoUnitario\": 29.90, \"totaleRiga\": 29.90 } ], \"totale\": 1829.70, \"stato\": \"RICEVUTO\" }"))),
            @ApiResponse(responseCode = "404", description = "Ordine non trovato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable @Positive Long id) {
        log.info("Fetching order with ID: {}", id);
        OrderDTO orderDTO = orderService.getOrderById(id);
        OrderResponse orderResponse = orderMapper.toResponse(orderDTO);
        log.atInfo().log("Order fetched: {}", orderResponse);
        return ResponseEntity.ok(orderResponse);
    }

    @GetMapping("/admin/ordini")
    @Operation(summary = "Recupera tutti gli ordini", description = "Recupera i dettagli di tutti gli ordini, opzionalmente filtrati per stato.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ordini recuperati con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class)))
    })
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(name = "stato", required = false) StatoEnum statoOrdine) {
        log.info("Fetching all orders with status: {}", statoOrdine);
        List<OrderDTO> orderDTOs = orderService.getAllOrders(statoOrdine);
        List<OrderResponse> orderResponses = orderDTOs.stream()
                .map(orderMapper::toResponse)
                .toList();
        return ResponseEntity.ok(orderResponses);
    }

    @PatchMapping("/admin/ordini/{id}/stato")
    @Operation(summary = "Aggiorna lo stato di un ordine", description = "Aggiorna lo stato di un ordine specifico utilizzando l'ID dell'ordine.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stato dell'ordine aggiornato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ordine non trovato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id, @RequestParam String statoOrdine) {
        log.info("Updating status for order with ID: {}", id);
        OrderDTO orderDTO = orderService.updateStatus(id, StatoEnum.valueOf(statoOrdine));
        OrderResponse orderResponse = orderMapper.toResponse(orderDTO);
        log.atInfo().log("Order status updated: {}", orderResponse);
        return ResponseEntity.ok(orderResponse);
    }

    @GetMapping("/admin/statistiche/stato")
    @Operation(summary = "Recupera statistiche sugli ordini per stato", description = "Recupera le statistiche sugli ordini filtrate per stato.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistiche recuperate con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = StaticsDTO.class)))
    })
    public ResponseEntity<List<StaticsDTO>> getOrderStatistics() {
        log.info("Fetching order statistics.");
        List<StaticsDTO> statistics = orderService.getOrderStatistics();
        log.atInfo().log("Order statistics fetched: {}", statistics);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/user/clienti/{clienteId}")
    @Operation(summary = "Recupera tutti gli ordini di un cliente", description = "Recupera i dettagli di tutti gli ordini effettuati da un cliente specifico utilizzando l'ID del cliente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ordini del cliente recuperati con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrderResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente non trovato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<OrderResponse>> getOrdersByClienteId(@PathVariable @Positive Long clienteId) {
        log.info("Fetching orders for client with ID: {}", clienteId);
        List<OrderDTO> orderDTOs = orderService.getOrdersByClienteId(clienteId);
        List<OrderResponse> orderResponses = orderDTOs.stream()
                .map(orderMapper::toResponse)
                .toList();
        log.atInfo().log("Orders for client fetched: {}", orderResponses);
        return ResponseEntity.ok(orderResponses);
    }

    @GetMapping("/user/{id}/storico")
    @Operation(summary = "Recupera lo storico di un ordine", description = "Recupera tutti i cambiamenti effettuati di un ordine")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Storico recuperato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrdineHistoryResponse.class))),
            @ApiResponse(responseCode = "404", description = "Storico non trovato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<OrdineHistoryResponse>> getOrdineHistory(@PathVariable @Positive Long id) {
        List<OrdineHistoryDTO> ordineHistoryDTOS = ordineHistoryService.getOrdineHistoryById(id);
        List<OrdineHistoryResponse> ordineHistoryResponse = ordineHistoryDTOS.stream()
                .map(historyMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ordineHistoryResponse);
    }
}
