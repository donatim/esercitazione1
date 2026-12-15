package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.controller.model.response.ClientResponse;
import com.example.esercitazione1.repository.model.ClientEntity;
import com.example.esercitazione1.service.dto.ClientDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class ClientMapper {

    @Mapping(target = "ordini", ignore = true)
    public abstract ClientDTO toDTO(ClientEntity client);

    @Mapping(target = "ordini", ignore = true)
    public abstract ClientEntity toEntity(ClientDTO clientDTO);
    public abstract ClientResponse toResponse(ClientDTO clientDTO);
}
