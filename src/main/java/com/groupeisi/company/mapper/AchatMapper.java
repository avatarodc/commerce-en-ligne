package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.AchatDto;
import com.groupeisi.company.entities.Achat;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion entre Achat et AchatDto.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AchatMapper {

    @Mapping(source = "produit.id", target = "produitId")
    @Mapping(source = "produit.ref", target = "produitRef")
    @Mapping(source = "produit.name", target = "produitName")
    AchatDto toDto(Achat achat);

    @Mapping(target = "produit", ignore = true)
    Achat toEntity(AchatDto achatDto);

    List<AchatDto> toDtoList(List<Achat> achats);
}
