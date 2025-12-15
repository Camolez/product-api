package com.grupomateus.product.utils;

import com.grupomateus.product.domain.dto.ProductRequestDTO;
import com.grupomateus.product.domain.dto.ProductResponseDTO;
import com.grupomateus.product.domain.model.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductRequestDTO requestDTO);

    ProductResponseDTO toResponseDTO(Product entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromRequestDTO(ProductRequestDTO requestDTO, @MappingTarget Product entity);
}
