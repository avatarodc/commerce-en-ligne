package com.groupeisi.company.dao;

import com.groupeisi.company.entities.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository pour l'entité Vente.
 */
@Repository
public interface VenteRepository extends JpaRepository<Vente, Long> {

    List<Vente> findByProduitId(Long produitId);

    List<Vente> findByDatePBetween(Date dateDebut, Date dateFin);

    @Query("SELECT SUM(v.quantity) FROM Vente v WHERE v.produit.id = :produitId")
    Double sumQuantityByProduitId(@Param("produitId") Long produitId);
}
