package com.groupeisi.company.controller;

import com.groupeisi.company.dto.ProduitDto;
import com.groupeisi.company.service.IProduitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST pour la gestion des produits.
 * Base URL : /api/v1/produits
 */
@RestController
@RequestMapping("/api/v1/produits")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Produits", description = "API de gestion des produits")
public class ProduitController {

    private final IProduitService produitService;

    @GetMapping
    @Operation(summary = "Lister tous les produits",
               description = "Retourne la liste complète de tous les produits disponibles")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès",
                    content = @Content(schema = @Schema(implementation = ProduitDto.class)))
    })
    public ResponseEntity<List<ProduitDto>> findAll() {
        log.info("GET /api/v1/produits");
        return ResponseEntity.ok(produitService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un produit par ID",
               description = "Retourne un produit selon son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content)
    })
    public ResponseEntity<ProduitDto> findById(
            @Parameter(description = "Identifiant du produit", required = true, example = "1")
            @PathVariable Long id) {
        log.info("GET /api/v1/produits/{}", id);
        return ResponseEntity.ok(produitService.findById(id));
    }

    @GetMapping("/ref/{ref}")
    @Operation(summary = "Récupérer un produit par référence",
               description = "Retourne un produit selon sa référence unique")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "404", description = "Référence introuvable", content = @Content)
    })
    public ResponseEntity<ProduitDto> findByRef(
            @Parameter(description = "Référence unique du produit", required = true, example = "PROD-001")
            @PathVariable String ref) {
        log.info("GET /api/v1/produits/ref/{}", ref);
        return ResponseEntity.ok(produitService.findByRef(ref));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau produit",
               description = "Crée un produit. La référence doit être unique.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès"),
            @ApiResponse(responseCode = "409", description = "Référence déjà existante", content = @Content),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    public ResponseEntity<ProduitDto> save(
            @Valid @RequestBody ProduitDto produitDto) {
        log.info("POST /api/v1/produits - ref: {}", produitDto.getRef());
        return ResponseEntity.status(HttpStatus.CREATED).body(produitService.save(produitDto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un produit",
               description = "Met à jour les informations d'un produit existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content),
            @ApiResponse(responseCode = "409", description = "Référence déjà utilisée", content = @Content),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    public ResponseEntity<ProduitDto> update(
            @Parameter(description = "Identifiant du produit", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProduitDto produitDto) {
        log.info("PUT /api/v1/produits/{}", id);
        return ResponseEntity.ok(produitService.update(id, produitDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un produit",
               description = "Supprime définitivement un produit par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content)
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant du produit", required = true, example = "1")
            @PathVariable Long id) {
        log.info("DELETE /api/v1/produits/{}", id);
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
