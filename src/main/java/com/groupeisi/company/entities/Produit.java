package com.groupeisi.company.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.util.List;

/**
 * Entité représentant un produit dans le système de commerce en ligne.
 */
@Entity
@Table(name = "produits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"achats", "ventes"})
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ref", unique = true, nullable = false, length = 50)
    @NotBlank(message = "La référence est obligatoire")
    private String ref;

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    @Column(name = "stock", nullable = false)
    @NotNull(message = "Le stock est obligatoire")
    @PositiveOrZero(message = "Le stock doit être positif ou zéro")
    private Double stock;

    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Achat> achats;

    @OneToMany(mappedBy = "produit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Vente> ventes;
}
