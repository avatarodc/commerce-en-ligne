package com.groupeisi.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

/**
 * DTO pour la création/mise à jour d'un Produit.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitDto {

    private Long id;

    @NotBlank(message = "La référence est obligatoire")
    private String ref;

    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    @NotNull(message = "Le stock est obligatoire")
    @PositiveOrZero(message = "Le stock doit être positif ou zéro")
    private Double stock;
}
