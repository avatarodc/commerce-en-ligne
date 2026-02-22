package com.groupeisi.company.service;

import com.groupeisi.company.dao.AchatRepository;
import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dto.AchatDto;
import com.groupeisi.company.entities.Achat;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.AchatMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du AchatService")
class AchatServiceTest {

    @Mock
    private AchatRepository achatRepository;

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private AchatMapper achatMapper;

    @InjectMocks
    private AchatServiceImpl achatService;

    private Produit produit;
    private Achat achat;
    private AchatDto achatDto;

    @BeforeEach
    void setUp() {
        produit = Produit.builder()
                .id(1L)
                .ref("PROD-001")
                .name("Téléphone")
                .stock(5.0)
                .build();

        achat = Achat.builder()
                .id(1L)
                .dateP(new Date())
                .quantity(10.0)
                .produit(produit)
                .build();

        achatDto = AchatDto.builder()
                .id(1L)
                .dateP(new Date())
                .quantity(10.0)
                .produitId(1L)
                .produitRef("PROD-001")
                .produitName("Téléphone")
                .build();
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("Doit retourner la liste de tous les achats")
        void shouldReturnAllAchats() {
            when(achatRepository.findAll()).thenReturn(List.of(achat));
            when(achatMapper.toDtoList(anyList())).thenReturn(List.of(achatDto));

            List<AchatDto> result = achatService.findAll();

            assertThat(result).hasSize(1);
            verify(achatRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("Doit retourner l'achat par son id")
        void shouldReturnAchatById() {
            when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));
            when(achatMapper.toDto(achat)).thenReturn(achatDto);

            AchatDto result = achatService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si achat inexistant")
        void shouldThrowWhenAchatNotFound() {
            when(achatRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> achatService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("Doit enregistrer l'achat et incrémenter le stock")
        void shouldSaveAchatAndUpdateStock() {
            double stockInitial = produit.getStock(); // 5.0
            double quantiteAchat = achatDto.getQuantity(); // 10.0

            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
            when(achatMapper.toEntity(achatDto)).thenReturn(achat);
            when(achatRepository.save(any(Achat.class))).thenReturn(achat);
            when(achatMapper.toDto(achat)).thenReturn(achatDto);

            achatService.save(achatDto);

            // Le stock doit être augmenté
            assertThat(produit.getStock()).isEqualTo(stockInitial + quantiteAchat);
            verify(produitRepository).save(produit);
            verify(achatRepository).save(any(Achat.class));
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si le produit n'existe pas")
        void shouldThrowWhenProduitNotFound() {
            when(produitRepository.findById(99L)).thenReturn(Optional.empty());
            achatDto.setProduitId(99L);

            assertThatThrownBy(() -> achatService.save(achatDto))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("Doit supprimer l'achat existant")
        void shouldDeleteAchat() {
            when(achatRepository.existsById(1L)).thenReturn(true);
            doNothing().when(achatRepository).deleteById(1L);

            assertThatCode(() -> achatService.delete(1L)).doesNotThrowAnyException();
            verify(achatRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si achat inexistant")
        void shouldThrowWhenAchatNotFoundOnDelete() {
            when(achatRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> achatService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
