package com.groupeisi.company.service.impl;

import com.groupeisi.company.constants.ProduitMessages;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dto.ProduitDto;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.exception.BusinessException;
import com.groupeisi.company.exception.ErrorCode;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.ProduitMapper;
import com.groupeisi.company.service.IProduitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation du service de gestion des produits.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProduitServiceImpl implements IProduitService {

    private final ProduitRepository produitRepository;
    private final ProduitMapper produitMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProduitDto> findAll() {
        log.info(ProduitMessages.LOG_FIND_ALL);
        List<Produit> produits = produitRepository.findAll();
        log.debug(ProduitMessages.LOG_FIND_ALL_RESULT, produits.size());
        return produitMapper.toDtoList(produits);
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitDto findById(Long id) {
        log.info(ProduitMessages.LOG_FIND_BY_ID, id);
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.PRODUIT_NOT_FOUND,
                        String.format(ProduitMessages.ERR_NOT_FOUND, id)
                ));
        log.debug(ProduitMessages.LOG_FIND_BY_ID_FOUND, produit.getName());
        return produitMapper.toDto(produit);
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitDto findByRef(String ref) {
        log.info(ProduitMessages.LOG_FIND_BY_REF, ref);
        Produit produit = produitRepository.findByRef(ref)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.PRODUIT_REF_NOT_FOUND,
                        String.format(ProduitMessages.ERR_REF_NOT_FOUND, ref)
                ));
        return produitMapper.toDto(produit);
    }

    @Override
    public ProduitDto save(ProduitDto produitDto) {
        log.info(ProduitMessages.LOG_SAVE, produitDto.getRef());

        if (produitRepository.existsByRef(produitDto.getRef())) {
            throw new BusinessException(
                    ErrorCode.PRODUIT_REF_ALREADY_EXISTS,
                    String.format(ProduitMessages.ERR_REF_ALREADY_EXISTS, produitDto.getRef())
            );
        }

        Produit produit = produitMapper.toEntity(produitDto);
        Produit saved = produitRepository.save(produit);

        log.info(ProduitMessages.LOG_SAVE_SUCCESS, saved.getId());
        return produitMapper.toDto(saved);
    }

    @Override
    public ProduitDto update(Long id, ProduitDto produitDto) {
        log.info(ProduitMessages.LOG_UPDATE, id);

        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.PRODUIT_NOT_FOUND,
                        String.format(ProduitMessages.ERR_NOT_FOUND, id)
                ));

        if (produitRepository.existsByRefAndIdNot(produitDto.getRef(), id)) {
            throw new BusinessException(
                    ErrorCode.PRODUIT_REF_ALREADY_EXISTS,
                    String.format(ProduitMessages.ERR_REF_ALREADY_EXISTS, produitDto.getRef())
            );
        }

        produitMapper.updateEntityFromDto(produitDto, produit);
        Produit updated = produitRepository.save(produit);

        log.info(ProduitMessages.LOG_UPDATE_SUCCESS, updated.getId());
        return produitMapper.toDto(updated);
    }

    @Override
    public void delete(Long id) {
        log.info(ProduitMessages.LOG_DELETE, id);

        if (!produitRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    ErrorCode.PRODUIT_NOT_FOUND,
                    String.format(ProduitMessages.ERR_NOT_FOUND, id)
            );
        }

        produitRepository.deleteById(id);
        log.info(ProduitMessages.LOG_DELETE_SUCCESS, id);
    }
}
