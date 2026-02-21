package com.groupeisi.company.service;

import com.groupeisi.company.dto.ProduitDto;

import java.util.List;

/**
 * Interface de service pour la gestion des produits.
 */
public interface IProduitService {

    List<ProduitDto> findAll();

    ProduitDto findById(Long id);

    ProduitDto findByRef(String ref);

    ProduitDto save(ProduitDto produitDto);

    ProduitDto update(Long id, ProduitDto produitDto);

    void delete(Long id);
}
