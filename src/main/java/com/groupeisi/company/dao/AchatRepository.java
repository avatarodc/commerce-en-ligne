package com.groupeisi.company.dao;

import com.groupeisi.company.entities.Achat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository pour l'entité Achat.
 */
@Repository
public interface AchatRepository extends JpaRepository<Achat, Long> {

    List<Achat> findByProduitId(Long produitId);

    List<Achat> findByDatePBetween(Date dateDebut, Date dateFin);

    @Query("SELECT SUM(a.quantity) FROM Achat a WHERE a.produit.id = :produitId")
    Double sumQuantityByProduitId(@Param("produitId") Long produitId);
}
