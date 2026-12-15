package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.repository.model.RigaOrdineEntity;
import com.example.esercitazione1.service.dto.RigaOrdineDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class RigaOrdineMapper {

    @Mapping(target = "ordine", ignore = true)
    public abstract RigaOrdineDTO toDTO(RigaOrdineEntity rigaOrdineEntity);

    @Mapping(target = "ordine", ignore = true)
    public abstract RigaOrdineEntity toEntity(RigaOrdineDTO rigaOrdineDTO);
}
