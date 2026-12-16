package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.controller.model.response.RigaOrdineResponse;
import com.example.esercitazione1.repository.model.RigaOrdineEntity;
import com.example.esercitazione1.service.dto.RigaOrdineDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public abstract class RigaOrdineMapper {

    @Mapping(source = "product", target = "prodotto")
    @Mapping(target = "ordine", ignore = true)
    public abstract RigaOrdineDTO toDTO(RigaOrdineEntity rigaOrdineEntity);

    @Mapping(source = "prodotto", target = "product")
    @Mapping(target = "ordine", ignore = true)
    public abstract RigaOrdineEntity toEntity(RigaOrdineDTO rigaOrdineDTO);

    public abstract RigaOrdineResponse toResponse(RigaOrdineDTO rigaOrdineDTO);
}
