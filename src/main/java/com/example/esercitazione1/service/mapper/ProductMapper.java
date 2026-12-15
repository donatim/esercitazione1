package com.example.esercitazione1.service.mapper;

import com.example.esercitazione1.controller.model.response.ProductResponse;
import com.example.esercitazione1.repository.model.ProductEntity;
import com.example.esercitazione1.service.dto.ProductDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public abstract class ProductMapper {

    public abstract ProductDTO toDTO(ProductEntity productEntity);
    public abstract ProductEntity toEntity(ProductDTO productDTO);
    public abstract ProductResponse toResponse(ProductDTO productDTO);
}
