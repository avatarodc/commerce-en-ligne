package com.groupeisi.company.service;

import com.groupeisi.company.dto.VenteDto;

import java.util.List;

/**
 * Interface de service pour la gestion des ventes.
 */
public interface IVenteService {

    List<VenteDto> findAll();

    VenteDto findById(Long id);

    List<VenteDto> findByProduitId(Long produitId);

    VenteDto save(VenteDto venteDto);

    void delete(Long id);
}
