package com.example.esercitazione1.controller;

import com.example.esercitazione1.controller.model.request.ProductRequest;
import com.example.esercitazione1.controller.model.response.ProductResponse;
import com.example.esercitazione1.service.ProductService;
import com.example.esercitazione1.service.dto.ProductDTO;
import com.example.esercitazione1.service.mapper.ProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/prodotti")
@Slf4j
@Validated
public class ProductsController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @PostMapping
    @Operation(summary = "Crea un nuovo prodotto", description = "Crea un nuovo prodotto con i dettagli forniti nel corpo della richiesta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Prodotto creato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductResponse.class), examples = @ExampleObject(value = "{\"codice\": \"P001\",\"nome\": \"Prodotto 1\",\"descrizione\": \"Descrizione del prodotto 1\",\"prezzo\": 10.0,\"disponibile\": true}"))),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida"),
            @ApiResponse(responseCode = "500", description = "Errore interno del server")
    })
    public ResponseEntity<ProductResponse> createProduct(@RequestBody @Valid ProductRequest productRequest) {
        log.info("Creating a new product");
        ProductDTO productDTO = new ProductDTO();
        productDTO.setCodice(productRequest.getCodice());
        productDTO.setNome(productRequest.getNome());
        productDTO.setDescrizione(productRequest.getDescrizione());
        productDTO.setPrezzo(productRequest.getPrezzo());
        productDTO.setDisponibile(productRequest.getDisponibile());
        ProductResponse productResponse = productMapper.toResponse(productService.createProduct(productDTO));
        return ResponseEntity.status(HttpStatus.CREATED).body(productResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera un prodotto per ID", description = "Recupera un prodotto specifico utilizzando il suo ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Prodotto recuperato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "404", description = "Prodotto non trovato")
    })
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        log.info("Retrieving product with ID: {}", id);
        ProductDTO productDTO = productService.getProductById(id);
        ProductResponse productResponse = productMapper.toResponse(productDTO);
        return ResponseEntity.ok(productResponse);
    }

    @GetMapping
    @Operation(summary = "Recupera tutti i prodotti", description = "Recupera tutti i prodotti disponibili.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Prodotti recuperati con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "500", description = "Errore interno del server")
    })
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        log.info("Retrieving all products");
        List<ProductDTO> productDTOs = productService.getAllProducts();
        List<ProductResponse> productResponses = productDTOs.stream()
                .map(productMapper::toResponse)
                .toList();
        return ResponseEntity.ok(productResponses);
    }
}
