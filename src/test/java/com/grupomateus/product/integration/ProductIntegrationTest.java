package com.grupomateus.product.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grupomateus.product.domain.dto.ProductRequestDTO;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Testes de Integração - Product API")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductRequestDTO createRequestDTO() {
        return new ProductRequestDTO("Camiseta Teste"
                , "Descrição teste"
                , new BigDecimal("59.90")
                , 100);
    }

    @Test
    @DisplayName("POST /products - Cria produto com sucesso (201) e retornar ResponseDTO com ID")
    void create_DeveCriarProdutoComSucesso() throws Exception {
        ProductRequestDTO request = createRequestDTO();

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Camiseta Teste"))
                .andExpect(jsonPath("$.price").value(59.90))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("GET /products - Retorna lista com 200 ou 204")
    void findAll_DeveRetornarListaOuVazio() throws Exception {

        mockMvc.perform(get("/products"))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isCreated());


        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()")
                .value(Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("GET /products/{id} - Retorna produto ou 404 se inativo/não existir")
    void findById_DeveRetornarOu404() throws Exception {

        String createResponse = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.intValue()))
                .andExpect(jsonPath("$.active")
                .value(true));

        mockMvc.perform(delete("/products/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /products/{id} - Atualização parcial com sucesso")
    void update_DeveAtualizarParcial() throws Exception {
        String createResponse = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        ProductRequestDTO partial = new ProductRequestDTO(null
                , null
                , new BigDecimal("99.90")
                , null);

        mockMvc.perform(patch("/products/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partial)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(99.90))
                .andExpect(jsonPath("$.name").value("Camiseta Teste"));
    }

    @Test
    @DisplayName("DELETE /products/{id} - Desativa 204 e depois 404")
    void deactivate_DeveDesativarEVirar404() throws Exception {

        String createResponse = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(delete("/products/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/" + id))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Validação - Retorna 400 com campos inválidos")
    void create_ComCamposInvalidos_DeveRetornar400() throws Exception {
        ProductRequestDTO invalid = new ProductRequestDTO("", null, new BigDecimal("-10"), -5);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                .exists());
    }
}