package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dto.ProduitDto;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.exception.BusinessException;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.ProduitMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du ProduitService")
class ProduitServiceTest {

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private ProduitMapper produitMapper;

    @InjectMocks
    private ProduitServiceImpl produitService;

    private Produit produit;
    private ProduitDto produitDto;

    @BeforeEach
    void setUp() {
        produit = Produit.builder()
                .id(1L)
                .ref("PROD-001")
                .name("Ordinateur Portable")
                .stock(10.0)
                .build();

        produitDto = ProduitDto.builder()
                .id(1L)
                .ref("PROD-001")
                .name("Ordinateur Portable")
                .stock(10.0)
                .build();
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("Doit retourner la liste de tous les produits")
        void shouldReturnAllProduits() {
            when(produitRepository.findAll()).thenReturn(List.of(produit));
            when(produitMapper.toDtoList(anyList())).thenReturn(List.of(produitDto));

            List<ProduitDto> result = produitService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRef()).isEqualTo("PROD-001");
            verify(produitRepository).findAll();
        }

        @Test
        @DisplayName("Doit retourner une liste vide si aucun produit")
        void shouldReturnEmptyListWhenNoProduits() {
            when(produitRepository.findAll()).thenReturn(List.of());
            when(produitMapper.toDtoList(anyList())).thenReturn(List.of());

            List<ProduitDto> result = produitService.findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("Doit retourner le produit correspondant à l'id")
        void shouldReturnProduitById() {
            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
            when(produitMapper.toDto(produit)).thenReturn(produitDto);

            ProduitDto result = produitService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Ordinateur Portable");
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si produit inexistant")
        void shouldThrowWhenProduitNotFound() {
            when(produitRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> produitService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("Doit créer et retourner un nouveau produit")
        void shouldSaveProduit() {
            when(produitRepository.existsByRef("PROD-001")).thenReturn(false);
            when(produitMapper.toEntity(produitDto)).thenReturn(produit);
            when(produitRepository.save(produit)).thenReturn(produit);
            when(produitMapper.toDto(produit)).thenReturn(produitDto);

            ProduitDto result = produitService.save(produitDto);

            assertThat(result).isNotNull();
            assertThat(result.getRef()).isEqualTo("PROD-001");
            verify(produitRepository).save(any(Produit.class));
        }

        @Test
        @DisplayName("Doit lever BusinessException si la référence existe déjà")
        void shouldThrowWhenRefAlreadyExists() {
            when(produitRepository.existsByRef("PROD-001")).thenReturn(true);

            assertThatThrownBy(() -> produitService.save(produitDto))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("PROD-001");

            verify(produitRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("Doit mettre à jour et retourner le produit modifié")
        void shouldUpdateProduit() {
            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
            when(produitRepository.existsByRefAndIdNot("PROD-001", 1L)).thenReturn(false);
            when(produitRepository.save(produit)).thenReturn(produit);
            when(produitMapper.toDto(produit)).thenReturn(produitDto);

            ProduitDto result = produitService.update(1L, produitDto);

            assertThat(result).isNotNull();
            verify(produitRepository).save(any(Produit.class));
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si produit inexistant")
        void shouldThrowWhenProduitNotFoundOnUpdate() {
            when(produitRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> produitService.update(99L, produitDto))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("Doit supprimer le produit existant")
        void shouldDeleteProduit() {
            when(produitRepository.existsById(1L)).thenReturn(true);
            doNothing().when(produitRepository).deleteById(1L);

            assertThatCode(() -> produitService.delete(1L))
                    .doesNotThrowAnyException();

            verify(produitRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si produit inexistant")
        void shouldThrowWhenProduitNotFoundOnDelete() {
            when(produitRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> produitService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
