package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.VenteDto;
import com.groupeisi.company.entities.Vente;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion entre Vente et VenteDto.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface VenteMapper {

    @Mapping(source = "produit.id", target = "produitId")
    @Mapping(source = "produit.ref", target = "produitRef")
    @Mapping(source = "produit.name", target = "produitName")
    VenteDto toDto(Vente vente);

    @Mapping(target = "produit", ignore = true)
    Vente toEntity(VenteDto venteDto);

    List<VenteDto> toDtoList(List<Vente> ventes);
}
