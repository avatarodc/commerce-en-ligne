package com.groupeisi.company.service.impl;

import com.groupeisi.company.constants.AchatMessages;
import com.groupeisi.company.dao.AchatRepository;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dto.AchatDto;
import com.groupeisi.company.entities.Achat;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.exception.ErrorCode;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.AchatMapper;
import com.groupeisi.company.service.IAchatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation du service de gestion des achats.
 * Un achat incrémente le stock du produit associé.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AchatServiceImpl implements IAchatService {

    private final AchatRepository achatRepository;
    private final ProduitRepository produitRepository;
    private final AchatMapper achatMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AchatDto> findAll() {
        log.info(AchatMessages.LOG_FIND_ALL);
        List<Achat> achats = achatRepository.findAll();
        log.debug(AchatMessages.LOG_FIND_ALL_RESULT, achats.size());
        return achatMapper.toDtoList(achats);
    }

    @Override
    @Transactional(readOnly = true)
    public AchatDto findById(Long id) {
        log.info(AchatMessages.LOG_FIND_BY_ID, id);
        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.ACHAT_NOT_FOUND,
                        String.format(AchatMessages.ERR_NOT_FOUND, id)
                ));
        return achatMapper.toDto(achat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchatDto> findByProduitId(Long produitId) {
        log.info(AchatMessages.LOG_FIND_BY_PRODUIT, produitId);

        if (!produitRepository.existsById(produitId)) {
            throw new ResourceNotFoundException(
                    ErrorCode.ACHAT_PRODUIT_NOT_FOUND,
                    String.format(AchatMessages.ERR_PRODUIT_NOT_FOUND, produitId)
            );
        }

        return achatMapper.toDtoList(achatRepository.findByProduitId(produitId));
    }

    @Override
    public AchatDto save(AchatDto achatDto) {
        log.info(AchatMessages.LOG_SAVE, achatDto.getProduitId());

        Produit produit = produitRepository.findById(achatDto.getProduitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.ACHAT_PRODUIT_NOT_FOUND,
                        String.format(AchatMessages.ERR_PRODUIT_NOT_FOUND, achatDto.getProduitId())
                ));

        Achat achat = achatMapper.toEntity(achatDto);
        achat.setProduit(produit);

        double newStock = produit.getStock() + achatDto.getQuantity();
        produit.setStock(newStock);
        produitRepository.save(produit);

        Achat saved = achatRepository.save(achat);
        log.info(AchatMessages.LOG_SAVE_SUCCESS, saved.getId(), produit.getName(), newStock);

        return achatMapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        log.info(AchatMessages.LOG_DELETE, id);

        if (!achatRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    ErrorCode.ACHAT_NOT_FOUND,
                    String.format(AchatMessages.ERR_NOT_FOUND, id)
            );
        }

        achatRepository.deleteById(id);
        log.info(AchatMessages.LOG_DELETE_SUCCESS, id);
    }
}
