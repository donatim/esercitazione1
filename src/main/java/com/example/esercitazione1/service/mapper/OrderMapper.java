package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.controller.model.response.OrderResponse;
import com.example.esercitazione1.repository.model.OrderEntity;
import com.example.esercitazione1.service.dto.OrderDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ClientMapper.class, RigaOrdineMapper.class})
public abstract class OrderMapper {

   public abstract OrderDTO toDTO(OrderEntity entity);

   public abstract OrderEntity toEntity(OrderDTO dto);

   public abstract OrderResponse toResponse(OrderDTO dto);
}
