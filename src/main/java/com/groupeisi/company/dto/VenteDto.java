package com.groupeisi.company.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.Date;

/**
 * DTO pour la création/mise à jour d'une Vente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VenteDto {

    private Long id;

    @NotNull(message = "La date de vente est obligatoire")
    private Date dateP;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    private Double quantity;

    @NotNull(message = "L'identifiant du produit est obligatoire")
    private Long produitId;

    // Champ en lecture seule pour afficher les infos du produit
    private String produitRef;
    private String produitName;
}
