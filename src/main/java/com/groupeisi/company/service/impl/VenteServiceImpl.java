package com.groupeisi.company.service.impl;

import com.groupeisi.company.constants.VenteMessages;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dao.VenteRepository;
import com.groupeisi.company.dto.VenteDto;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.entities.Vente;
import com.groupeisi.company.exception.BusinessException;
import com.groupeisi.company.exception.ErrorCode;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.VenteMapper;
import com.groupeisi.company.service.IVenteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation du service de gestion des ventes.
 * Une vente décrémente le stock du produit associé.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VenteServiceImpl implements IVenteService {

    private final VenteRepository venteRepository;
    private final ProduitRepository produitRepository;
    private final VenteMapper venteMapper;

    @Override
    @Transactional(readOnly = true)
    public List<VenteDto> findAll() {
        log.info(VenteMessages.LOG_FIND_ALL);
        List<Vente> ventes = venteRepository.findAll();
        log.debug(VenteMessages.LOG_FIND_ALL_RESULT, ventes.size());
        return venteMapper.toDtoList(ventes);
    }

    @Override
    @Transactional(readOnly = true)
    public VenteDto findById(Long id) {
        log.info(VenteMessages.LOG_FIND_BY_ID, id);
        Vente vente = venteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.VENTE_NOT_FOUND,
                        String.format(VenteMessages.ERR_NOT_FOUND, id)
                ));
        return venteMapper.toDto(vente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VenteDto> findByProduitId(Long produitId) {
        log.info(VenteMessages.LOG_FIND_BY_PRODUIT, produitId);

        if (!produitRepository.existsById(produitId)) {
            throw new ResourceNotFoundException(
                    ErrorCode.VENTE_PRODUIT_NOT_FOUND,
                    String.format(VenteMessages.ERR_PRODUIT_NOT_FOUND, produitId)
            );
        }

        return venteMapper.toDtoList(venteRepository.findByProduitId(produitId));
    }

    @Override
    public VenteDto save(VenteDto venteDto) {
        log.info(VenteMessages.LOG_SAVE, venteDto.getProduitId());

        Produit produit = produitRepository.findById(venteDto.getProduitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.VENTE_PRODUIT_NOT_FOUND,
                        String.format(VenteMessages.ERR_PRODUIT_NOT_FOUND, venteDto.getProduitId())
                ));

        if (produit.getStock() < venteDto.getQuantity()) {
            throw new BusinessException(
                    ErrorCode.VENTE_STOCK_INSUFFISANT,
                    String.format(VenteMessages.ERR_STOCK_INSUFFISANT,
                            produit.getName(), produit.getStock(), venteDto.getQuantity())
            );
        }

        Vente vente = venteMapper.toEntity(venteDto);
        vente.setProduit(produit);

        double newStock = produit.getStock() - venteDto.getQuantity();
        produit.setStock(newStock);
        produitRepository.save(produit);

        Vente saved = venteRepository.save(vente);
        log.info(VenteMessages.LOG_SAVE_SUCCESS, saved.getId(), produit.getName(), newStock);

        return venteMapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        log.info(VenteMessages.LOG_DELETE, id);

        if (!venteRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    ErrorCode.VENTE_NOT_FOUND,
                    String.format(VenteMessages.ERR_NOT_FOUND, id)
            );
        }

        venteRepository.deleteById(id);
        log.info(VenteMessages.LOG_DELETE_SUCCESS, id);
    }
}
