package com.grupomateus.product.service;

import com.grupomateus.product.domain.dto.ProductRequestDTO;
import com.grupomateus.product.domain.dto.ProductResponseDTO;

import java.util.List;

public interface ProductService {

    ProductResponseDTO create(ProductRequestDTO product);

    List<ProductResponseDTO> findAll();

    ProductResponseDTO findById(Long id);

    ProductResponseDTO update(Long id, ProductRequestDTO product);

    void deactivate(Long id);
}
