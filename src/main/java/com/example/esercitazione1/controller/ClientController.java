package com.example.esercitazione1.controller;

import com.example.esercitazione1.controller.model.request.ClientRequest;
import com.example.esercitazione1.controller.model.response.ClientResponse;
import com.example.esercitazione1.service.ClientService;
import com.example.esercitazione1.service.dto.ClientDTO;
import com.example.esercitazione1.service.impl.ExternalCapCheckService;
import com.example.esercitazione1.service.mapper.ClientMapper;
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
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/clienti")
@Slf4j
@Validated
public class ClientController {

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientMapper clientMapper;

    @PostMapping
    @Operation(summary = "Crea un nuovo cliente", description = "Crea un nuovo cliente con i dettagli forniti nel corpo della richiesta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente creato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClientResponse.class), examples = @ExampleObject(value = "{\"nome\": \"Mario\", \"email\": \"mario.rossi@example.com\", \"telefono\": \"1234567890\", \"indirizzo\": \"Via Roma 1\", \"citta\": \"Roma\", \"cap\": \"00100\"}"))),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Errore interno del server", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ClientResponse> createClient(@RequestBody @Valid ClientRequest clientRequest) {
        log.info("Creating client with request: {}", clientRequest);
        ClientDTO clientDto = new ClientDTO();
        clientDto.setNome(clientRequest.getNome());
        clientDto.setEmail(clientRequest.getEmail());
        clientDto.setTelefono(clientRequest.getTelefono());
        clientDto.setIndirizzo(clientRequest.getIndirizzo());
        clientDto.setCitta(clientRequest.getCitta());
        clientDto.setCap(clientRequest.getCap());
        ClientResponse clientResponse = clientMapper.toResponse(clientService.createClient(clientDto));
        log.atInfo().log("Client created: {}", clientResponse);
        return ResponseEntity.status(201).body(clientResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera un cliente per ID", description = "Recupera i dettagli di un cliente specifico utilizzando il suo ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente recuperato con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClientResponse.class), examples = @ExampleObject(value = "{\"id\": 1, \"nome\": \"Mario\", \"email\": \"mario.rossi@example.com\", \"telefono\": \"1234567890\", \"indirizzo\": \"Via Roma 1\", \"citta\": \"Roma\", \"cap\": \"00100\"}"))),
            @ApiResponse(responseCode = "404", description = "Cliente non trovato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        ClientDTO clientDto = clientService.getClientById(id);
        if (clientDto == null) {
            return ResponseEntity.status(404).build();
        }
        ClientResponse clientResponse = clientMapper.toResponse(clientDto);
        return ResponseEntity.ok(clientResponse);
    }

    @GetMapping
    @Operation(summary = "Recupera tutti i clienti", description = "Recupera la lista di tutti i clienti.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista dei clienti recuperata con successo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClientResponse.class)))
    })
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        List<ClientDTO> clientDtos = clientService.getAllClients();
        List<ClientResponse> clientResponses = clientDtos.stream()
                .map(clientMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clientResponses);
    }
}
