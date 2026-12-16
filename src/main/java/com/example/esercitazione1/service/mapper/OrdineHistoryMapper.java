package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.controller.model.response.OrdineHistoryResponse;
import com.example.esercitazione1.service.dto.OrdineHistoryDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public abstract class OrdineHistoryMapper {

    public abstract OrdineHistoryResponse toResponse(OrdineHistoryDTO ordineHistoryDTO);
}
