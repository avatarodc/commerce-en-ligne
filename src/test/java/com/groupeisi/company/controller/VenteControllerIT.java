package com.groupeisi.company.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dao.VenteRepository;
import com.groupeisi.company.dto.VenteDto;
import com.groupeisi.company.entities.Produit;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour VenteController.
 * Couvre particulièrement la règle métier du stock insuffisant.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Tests d'intégration VenteController")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class VenteControllerIT {

    private static final String BASE_URL = "/api/v1/ventes";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private VenteRepository venteRepository;

    private Produit produit;

    @BeforeEach
    void setUp() {
        venteRepository.deleteAll();
        produitRepository.deleteAll();
        produit = produitRepository.save(
                Produit.builder()
                        .ref("PROD-TEST")
                        .name("Téléphone")
                        .stock(10.0)
                        .build()
        );
    }

    @Test
    @Order(1)
    @DisplayName("POST /ventes → 201 vente réussie et stock décrémenté")
    void shouldCreateVenteAndDecrementStock() throws Exception {
        VenteDto dto = VenteDto.builder()
                .dateP(new Date())
                .quantity(3.0)
                .produitId(produit.getId())
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity", is(3.0)))
                .andExpect(jsonPath("$.produitId", is(produit.getId().intValue())));

        // Vérifier que le stock a été mis à jour en base
        Produit updated = produitRepository.findById(produit.getId()).orElseThrow();
        Assertions.assertEquals(7.0, updated.getStock());
    }

    @Test
    @Order(2)
    @DisplayName("POST /ventes → 422 si stock insuffisant")
    void shouldReturn422WhenStockInsuffisant() throws Exception {
        VenteDto dto = VenteDto.builder()
                .dateP(new Date())
                .quantity(100.0)  // Stock disponible = 10.0 seulement
                .produitId(produit.getId())
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code", is("VENTE_003")))
                .andExpect(jsonPath("$.message", containsString("Stock insuffisant")));
    }

    @Test
    @Order(3)
    @DisplayName("GET /ventes/produit/{id} → liste des ventes du produit")
    void shouldReturnVentesByProduit() throws Exception {
        // Créer une vente d'abord
        VenteDto dto = VenteDto.builder()
                .dateP(new Date())
                .quantity(2.0)
                .produitId(produit.getId())
                .build();

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // Puis récupérer les ventes du produit
        mockMvc.perform(get(BASE_URL + "/produit/{id}", produit.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(4)
    @DisplayName("DELETE /ventes/{id} → 204 suppression réussie")
    void shouldDeleteVente() throws Exception {
        // Créer une vente
        VenteDto dto = VenteDto.builder()
                .dateP(new Date())
                .quantity(1.0)
                .produitId(produit.getId())
                .build();

        String response = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andReturn().getResponse().getContentAsString();

        Long venteId = objectMapper.readTree(response).get("id").asLong();

        // Supprimer
        mockMvc.perform(delete(BASE_URL + "/{id}", venteId))
                .andExpect(status().isNoContent());
    }
}
