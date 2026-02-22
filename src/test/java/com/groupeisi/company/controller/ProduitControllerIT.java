package com.groupeisi.company.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dto.ProduitDto;
import com.groupeisi.company.entities.Produit;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour ProduitController.
 * Utilise H2 en mémoire (profil "test") et MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Tests d'intégration ProduitController")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProduitControllerIT {

    private static final String BASE_URL = "/api/v1/produits";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProduitRepository produitRepository;

    private Produit produitEnBase;

    @BeforeEach
    void setUp() {
        produitRepository.deleteAll();
        produitEnBase = produitRepository.save(
                Produit.builder()
                        .ref("PROD-001")
                        .name("Ordinateur Portable")
                        .stock(10.0)
                        .build()
        );
    }

    // ── GET /api/v1/produits ─────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("GET /produits → 200 avec la liste")
    void shouldReturnAllProduits() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ref", is("PROD-001")))
                .andExpect(jsonPath("$[0].name", is("Ordinateur Portable")));
    }

    // ── GET /api/v1/produits/{id} ────────────────────────────

    @Test
    @Order(2)
    @DisplayName("GET /produits/{id} → 200 si produit trouvé")
    void shouldReturnProduitById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/{id}", produitEnBase.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ref", is("PROD-001")))
                .andExpect(jsonPath("$.stock", is(10.0)));
    }

    @Test
    @Order(3)
    @DisplayName("GET /produits/{id} → 404 si produit inexistant")
    void shouldReturn404WhenProduitNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/{id}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("PROD_001")));
    }

    // ── POST /api/v1/produits ────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("POST /produits → 201 création réussie")
    void shouldCreateProduit() throws Exception {
        ProduitDto dto = ProduitDto.builder()
                .ref("PROD-002")
                .name("Tablette")
                .stock(5.0)
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.ref", is("PROD-002")))
                .andExpect(jsonPath("$.name", is("Tablette")));
    }

    @Test
    @Order(5)
    @DisplayName("POST /produits → 409 si référence dupliquée")
    void shouldReturn409WhenRefAlreadyExists() throws Exception {
        ProduitDto dto = ProduitDto.builder()
                .ref("PROD-001")  // déjà existante
                .name("Autre produit")
                .stock(3.0)
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("PROD_002")));
    }

    @Test
    @Order(6)
    @DisplayName("POST /produits → 400 si champs obligatoires manquants")
    void shouldReturn400WhenValidationFails() throws Exception {
        ProduitDto dto = ProduitDto.builder()
                .ref("")         // ref vide → invalide
                .name("Test")
                .stock(-1.0)     // stock négatif → invalide
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")));
    }

    // ── PUT /api/v1/produits/{id} ────────────────────────────

    @Test
    @Order(7)
    @DisplayName("PUT /produits/{id} → 200 mise à jour réussie")
    void shouldUpdateProduit() throws Exception {
        ProduitDto dto = ProduitDto.builder()
                .ref("PROD-001")
                .name("Ordinateur Portable UPDATED")
                .stock(20.0)
                .build();

        mockMvc.perform(put(BASE_URL + "/{id}", produitEnBase.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Ordinateur Portable UPDATED")))
                .andExpect(jsonPath("$.stock", is(20.0)));
    }

    // ── DELETE /api/v1/produits/{id} ─────────────────────────

    @Test
    @Order(8)
    @DisplayName("DELETE /produits/{id} → 204 suppression réussie")
    void shouldDeleteProduit() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/{id}", produitEnBase.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @Order(9)
    @DisplayName("DELETE /produits/{id} → 404 si inexistant")
    void shouldReturn404WhenDeleteNotFound() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/{id}", 9999L))
                .andExpect(status().isNotFound());
    }
}
