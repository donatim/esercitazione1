package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.exception.ClientNotFoundException;
import com.example.esercitazione1.repository.ClientRepository;
import com.example.esercitazione1.repository.model.ClientEntity;
import com.example.esercitazione1.service.ClientService;
import com.example.esercitazione1.service.dto.ClientDTO;
import com.example.esercitazione1.service.mapper.ClientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ClientMapper clientMapper;

    @Autowired
    private ExternalCapCheckService externalCapCheckService;

    @Override
    public ClientDTO createClient(ClientDTO clientDTO) {
        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setNome(clientDTO.getNome());
        clientEntity.setEmail(clientDTO.getEmail());
        clientEntity.setTelefono(clientDTO.getTelefono());
        clientEntity.setIndirizzo(clientDTO.getIndirizzo());
        clientEntity.setCitta(clientDTO.getCitta());
        if(!externalCapCheckService.checkCap(clientDTO.getCap())) {
            throw new IllegalArgumentException("Invalid CAP provided");
        }
        clientEntity.setCap(clientDTO.getCap());
        return clientMapper.toDTO(clientRepository.save(clientEntity));
    }

    @Override
    public ClientDTO getClientById(Long id) {
        return clientMapper.toDTO(clientRepository.findById(id).orElseThrow(ClientNotFoundException::new));
    }

    @Override
    public List<ClientDTO> getAllClients() {
        List<ClientEntity> clientEntities = clientRepository.findAll();
        return clientEntities.stream()
                .map(clientMapper::toDTO)
                .toList();
    }

    @Override
    public ClientDTO updateClient(Long id, ClientDTO clientDTO) {
        ClientEntity clientEntity = clientRepository.findById(id).orElseThrow(ClientNotFoundException::new);
        clientEntity.setNome(clientDTO.getNome());
        clientEntity.setEmail(clientDTO.getEmail());
        clientEntity.setTelefono(clientDTO.getTelefono());
        clientEntity.setIndirizzo(clientDTO.getIndirizzo());
        clientEntity.setCitta(clientDTO.getCitta());
        if(!externalCapCheckService.checkCap(clientDTO.getCap())) {
            throw new IllegalArgumentException("Invalid CAP provided");
        }
        clientEntity.setCap(clientDTO.getCap());
        return clientMapper.toDTO(clientRepository.save(clientEntity));
    }

    @Override
    public void deleteClient(Long id) {
        ClientEntity clientEntity = clientRepository.findById(id).orElseThrow(ClientNotFoundException::new);
        clientRepository.delete(clientEntity);
    }
}
