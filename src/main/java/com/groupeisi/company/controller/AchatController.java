package com.groupeisi.company.controller;

import com.groupeisi.company.dto.AchatDto;
import com.groupeisi.company.service.IAchatService;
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
 * Controller REST pour la gestion des achats.
 * Un achat incrémente automatiquement le stock du produit associé.
 * Base URL : /api/v1/achats
 */
@RestController
@RequestMapping("/api/v1/achats")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Achats", description = "API de gestion des achats — chaque achat incrémente le stock du produit")
public class AchatController {

    private final IAchatService achatService;

    @GetMapping
    @Operation(summary = "Lister tous les achats",
               description = "Retourne la liste complète de tous les achats enregistrés")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès",
                    content = @Content(schema = @Schema(implementation = AchatDto.class)))
    })
    public ResponseEntity<List<AchatDto>> findAll() {
        log.info("GET /api/v1/achats");
        return ResponseEntity.ok(achatService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un achat par ID",
               description = "Retourne un achat selon son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Achat trouvé"),
            @ApiResponse(responseCode = "404", description = "Achat introuvable", content = @Content)
    })
    public ResponseEntity<AchatDto> findById(
            @Parameter(description = "Identifiant de l'achat", required = true, example = "1")
            @PathVariable Long id) {
        log.info("GET /api/v1/achats/{}", id);
        return ResponseEntity.ok(achatService.findById(id));
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Lister les achats d'un produit",
               description = "Retourne tous les achats associés à un produit donné")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content)
    })
    public ResponseEntity<List<AchatDto>> findByProduitId(
            @Parameter(description = "Identifiant du produit", required = true, example = "1")
            @PathVariable Long produitId) {
        log.info("GET /api/v1/achats/produit/{}", produitId);
        return ResponseEntity.ok(achatService.findByProduitId(produitId));
    }

    @PostMapping
    @Operation(summary = "Enregistrer un achat",
               description = "Crée un achat et **incrémente automatiquement le stock** du produit associé")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Achat enregistré, stock mis à jour"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable", content = @Content),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    public ResponseEntity<AchatDto> save(
            @Valid @RequestBody AchatDto achatDto) {
        log.info("POST /api/v1/achats - produitId: {}", achatDto.getProduitId());
        return ResponseEntity.status(HttpStatus.CREATED).body(achatService.save(achatDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un achat",
               description = "Supprime définitivement un achat par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Achat supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Achat introuvable", content = @Content)
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de l'achat", required = true, example = "1")
            @PathVariable Long id) {
        log.info("DELETE /api/v1/achats/{}", id);
        achatService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
