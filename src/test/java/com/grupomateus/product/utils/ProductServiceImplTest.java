package com.grupomateus.product.utils;

import com.grupomateus.product.domain.dto.ProductRequestDTO;
import com.grupomateus.product.domain.dto.ProductResponseDTO;
import com.grupomateus.product.domain.model.Product;
import com.grupomateus.product.domain.exceptions.ProductNotFoundException;
import com.grupomateus.product.infrastructure.dao.GenericDAO;
import com.grupomateus.product.infrastructure.dao.factory.GenericDAOFactory;
import com.grupomateus.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários do ProductServiceImpl")
class ProductServiceImplTest {

    @Mock
    private GenericDAOFactory daoFactory;

    @Mock
    private GenericDAO<Product, Long> productDAO;

    @Mock
    private ProductMapper productMapper;

    private ProductServiceImpl productService;

    private Product activeProduct;
    private Product inactiveProduct;
    private ProductRequestDTO requestDTO;
    private ProductResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        when(daoFactory.createDAO(any(Class.class))).thenReturn(productDAO);
        productService = new ProductServiceImpl(daoFactory, productMapper);

        requestDTO = new ProductRequestDTO("Camiseta"
                , "Algodão"
                , new BigDecimal("59.90")
                , 100);

        responseDTO = new ProductResponseDTO(
                1L
                , "Camiseta"
                , "Algodão"
                , new BigDecimal("59.90")
                , 100
                , true
                , null
                , null
        );

        activeProduct = new Product();
        activeProduct.setId(1L);
        activeProduct.setName("Camiseta");
        activeProduct.setDescription("Algodão");
        activeProduct.setPrice(new BigDecimal("59.90"));
        activeProduct.setStockQuantity(100);
        activeProduct.setActive(true);

        inactiveProduct = new Product();
        inactiveProduct.setId(2L);
        inactiveProduct.setName("Calça");
        inactiveProduct.setActive(false);
    }

    @Test
    @DisplayName("create - Cria produto com sucesso")
    void create_DeveCriarProdutoComSucesso() {
        when(productMapper.toEntity(requestDTO)).thenReturn(activeProduct);
        when(productDAO.save(any(Product.class))).thenReturn(activeProduct);
        when(productMapper.toResponseDTO(activeProduct)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.create(requestDTO);

        assertNotNull(result);
        assertEquals("Camiseta", result.name());
        assertEquals(1L, result.id());
        verify(productDAO).save(any(Product.class));
    }

    @Test
    @DisplayName("findAll - Retorna apenas produtos ativos")
    void findAll_DeveRetornarApenasAtivos() {
        List<Product> allProducts = Arrays.asList(activeProduct, inactiveProduct);
        when(productDAO.findAll()).thenReturn(allProducts);
        when(productMapper.toResponseDTO(activeProduct)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.findAll();

        assertEquals(1, result.size());
        assertEquals("Camiseta", result.get(0).name());
        verify(productMapper, never()).toResponseDTO(inactiveProduct);
    }

    @Test
    @DisplayName("findById - Retorna produto ativo")
    void findById_DeveRetornarProdutoAtivo() {
        when(productDAO.findById(1L)).thenReturn(Optional.of(activeProduct));
        when(productMapper.toResponseDTO(activeProduct)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.findById(1L);

        assertNotNull(result);
        assertEquals("Camiseta", result.name());
        assertTrue(result.active());
    }

    @Test
    @DisplayName("findById - Lança exceção se produto inativo")
    void findById_DeveLancarExcecaoSeInativo() {
        when(productDAO.findById(2L)).thenReturn(Optional.of(inactiveProduct));
        assertThrows(ProductNotFoundException.class, () -> productService.findById(2L));
    }

    @Test
    @DisplayName("findById - Lança exceção se não encontrado")
    void findById_DeveLancarExcecaoSeNaoEncontrado() {
        when(productDAO.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> productService.findById(999L));
    }

    @Test
    @DisplayName("update - Atualiza produto ativo com campos parciais")
    void update_DeveAtualizarProdutoAtivo() {
        ProductRequestDTO partialDTO = new ProductRequestDTO(null, null, new BigDecimal("79.90"), null);

        when(productDAO.findById(1L)).thenReturn(Optional.of(activeProduct));
        when(productDAO.update(activeProduct)).thenReturn(activeProduct);
        when(productMapper.toResponseDTO(activeProduct)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.update(1L, partialDTO);

        verify(productMapper).updateFromRequestDTO(partialDTO, activeProduct);
        verify(productDAO).update(activeProduct);
        assertNotNull(result);
    }

    @Test
    @DisplayName("update - Lança exceção se produto inativo")
    void update_DeveLancarExcecaoSeInativo() {
        when(productDAO.findById(2L)).thenReturn(Optional.of(inactiveProduct));
        assertThrows(ProductNotFoundException.class, () -> productService.update(2L, requestDTO));
    }

    @Test
    @DisplayName("deactivate - Desativa produto ativo")
    void deactivate_DeveDesativarProdutoAtivo() {
        when(productDAO.findById(1L)).thenReturn(Optional.of(activeProduct));

        productService.deactivate(1L);

        assertFalse(activeProduct.isActive());
        verify(productDAO).update(activeProduct);
    }

    @Test
    @DisplayName("deactivate - Lança exceção se produto inativo ou não encontrado")
    void deactivate_DeveLancarExcecaoSeInativoOuNaoEncontrado() {
        inactiveProduct.setActive(false);
        when(productDAO.findById(2L)).thenReturn(Optional.of(inactiveProduct));

        assertThrows(ProductNotFoundException.class, () -> productService.deactivate(2L));
    }
}