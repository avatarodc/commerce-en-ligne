package com.groupeisi.company.service;

import com.groupeisi.company.dto.AchatDto;

import java.util.List;

/**
 * Interface de service pour la gestion des achats.
 */
public interface IAchatService {

    List<AchatDto> findAll();

    AchatDto findById(Long id);

    List<AchatDto> findByProduitId(Long produitId);

    AchatDto save(AchatDto achatDto);

    void delete(Long id);
}
