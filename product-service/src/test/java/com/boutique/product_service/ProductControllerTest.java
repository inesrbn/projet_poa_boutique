package com.boutique.product_service;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.boutique.product_service.model.Product;
import com.boutique.product_service.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    private Product produitTest;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        produitTest = productRepository.save(
                new Product("Clavier test", "Clavier mécanique", new BigDecimal("79.99"), 5, null)
        );
    }

    @Test
    void devraitRetournerLaListeDesProduits() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom", is("Clavier test")))
                .andExpect(jsonPath("$[0].stock", is(5)));
    }

    @Test
    void devraitRetourner404SiProduitInexistant() throws Exception {
        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void devraitReserverLeStockQuandSuffisant() throws Exception {
        mockMvc.perform(post("/api/products/{id}/reserve", produitTest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(3)));
    }

    @Test
    void devraitRetourner409SiStockInsuffisant() throws Exception {
        mockMvc.perform(post("/api/products/{id}/reserve", produitTest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 10}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/products/{id}", produitTest.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(5)));
    }

    @Test
    void devraitLibererLeStock() throws Exception {
        mockMvc.perform(post("/api/products/{id}/release", produitTest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(8)));
    }
}