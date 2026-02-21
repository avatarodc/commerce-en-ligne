package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.ProduitDto;
import com.groupeisi.company.entities.Produit;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion entre Produit et ProduitDto.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProduitMapper {

    ProduitDto toDto(Produit produit);

    @Mapping(target = "achats", ignore = true)
    @Mapping(target = "ventes", ignore = true)
    Produit toEntity(ProduitDto produitDto);

    List<ProduitDto> toDtoList(List<Produit> produits);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "achats", ignore = true)
    @Mapping(target = "ventes", ignore = true)
    void updateEntityFromDto(ProduitDto dto, @MappingTarget Produit produit);
}
