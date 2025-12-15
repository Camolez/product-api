package com.grupomateus.product.service.impl;

import com.grupomateus.product.domain.dto.ProductRequestDTO;
import com.grupomateus.product.domain.dto.ProductResponseDTO;
import com.grupomateus.product.domain.model.Product;

import com.grupomateus.product.infrastructure.dao.GenericDAO;
import com.grupomateus.product.infrastructure.dao.factory.GenericDAOFactory;
import com.grupomateus.product.domain.exceptions.ProductNotFoundException;
import com.grupomateus.product.service.ProductService;
import com.grupomateus.product.utils.ProductMapper;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductServiceImpl.class);

    private static final String PRODUCT_NOT_FOUND_MSG = "Produto com ID %d não encontrado ou inativado.";

    private final GenericDAO<Product, Long> productDAO;
    private final ProductMapper productMapper;


    public ProductServiceImpl(GenericDAOFactory daoFactory, ProductMapper productMapper) {
        this.productDAO = daoFactory.createDAO(Product.class);
        this.productMapper = productMapper;
    }

    @Override
    public ProductResponseDTO create(ProductRequestDTO request) {
        LOGGER.info("Criando novo produto: {}", request.getName());
        Product newProduct = productDAO.save(productMapper.toEntity(request));
        LOGGER.info("Produto criado com sucesso. ID: {}", newProduct.getId());
        return productMapper.toResponseDTO(newProduct);
    }
    @Override
    public List<ProductResponseDTO> findAll() {
        LOGGER.debug("Buscando todos os produtos ativos");
        List<ProductResponseDTO> products = productDAO.findAll().stream()
                .filter(Product::isActive)
                .map(productMapper::toResponseDTO)
                .toList();
        LOGGER.info("Retornando {} produto(s) ativo(s)", products.size());
        return products;
    }
    @Override
    public ProductResponseDTO findById(Long id) {
        LOGGER.debug("Buscando produto por ID: {}", id);
        ProductResponseDTO product = productMapper.toResponseDTO(getProductOrThrow(id));
        LOGGER.info("Produto encontrado: ID {}", id);
        return product;
    }
    @Override
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        LOGGER.info("Atualizando produto ID {} com dados parciais", id);
        Product existing = getProductOrThrow(id);
        productMapper.updateFromRequestDTO(request, existing);
        Product updated = productDAO.update(existing);
        LOGGER.info("Produto ID {} atualizado com sucesso", id);
        return productMapper.toResponseDTO(updated);
    }
    @Override
    public void deactivate(Long id) {
        LOGGER.info("Desativando produto ID {}", id);
        Product product = getProductOrThrow(id);
        product.deactivate();
        productDAO.update(product);
        LOGGER.info("Produto ID {} desativado com sucesso", id);
    }
    private Product getProductOrThrow(Long id) {
        return productDAO.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(String.format(PRODUCT_NOT_FOUND_MSG, id)));
    }

}