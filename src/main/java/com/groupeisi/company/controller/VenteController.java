package com.groupeisi.company.controller;

import com.groupeisi.company.dto.VenteDto;
import com.groupeisi.company.service.IVenteService;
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
 * Controller REST pour la gestion des ventes.
 * Une vente décrémente automatiquement le stock du produit associé.
 * Base URL : /api/v1/ventes
 */
@RestController
@RequestMapping("/api/v1/ventes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Ventes", description = "API de gestion des ventes — chaque vente décrémente le stock du produit")
public class VenteController {

    private final IVenteService venteService;

    @GetMapping
    @Operation(summary = "Lister toutes les ventes",
               description = "Retourne la liste complète de toutes les ventes enregistrées")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès",
                    content = @Content(schema = @Schema(implementation = VenteDto.class)))
    })
    public ResponseEntity<List<VenteDto>> findAll() {
        log.info("GET /api/v1/ventes");
        return ResponseEntity.ok(venteService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une vente par ID",
               description = "Retourne une vente selon son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vente trouvée"),
            @ApiResponse(responseCode = "404", description = "Vente introuvable", content = @Content)
    })
    public ResponseEntity<VenteDto> findById(
            @Parameter(description = "Identifiant de la vente", required = true, example = "1")
            @PathVariable Long id) {
        log.info("GET /api/v1/ventes/{}", id);
        return ResponseEntity.ok(venteService.findById(id));
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Lister les ventes d'un produit",
               description = "Retourne toutes les ventes associées à un produit donné")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content)
    })
    public ResponseEntity<List<VenteDto>> findByProduitId(
            @Parameter(description = "Identifiant du produit", required = true, example = "1")
            @PathVariable Long produitId) {
        log.info("GET /api/v1/ventes/produit/{}", produitId);
        return ResponseEntity.ok(venteService.findByProduitId(produitId));
    }

    @PostMapping
    @Operation(summary = "Enregistrer une vente",
               description = "Crée une vente et **décrémente automatiquement le stock** du produit.\n\n" +
                       "⚠️ Retourne une erreur **422** si le stock disponible est insuffisant.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vente enregistrée, stock mis à jour"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content),
            @ApiResponse(responseCode = "422", description = "Stock insuffisant", content = @Content),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    public ResponseEntity<VenteDto> save(
            @Valid @RequestBody VenteDto venteDto) {
        log.info("POST /api/v1/ventes - produitId: {}", venteDto.getProduitId());
        return ResponseEntity.status(HttpStatus.CREATED).body(venteService.save(venteDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une vente",
               description = "Supprime définitivement une vente par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Vente supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Vente introuvable", content = @Content)
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de la vente", required = true, example = "1")
            @PathVariable Long id) {
        log.info("DELETE /api/v1/ventes/{}", id);
        venteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
