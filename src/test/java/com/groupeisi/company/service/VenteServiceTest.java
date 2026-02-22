package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitRepository;
import com.groupeisi.company.dao.VenteRepository;
import com.groupeisi.company.dto.VenteDto;
import com.groupeisi.company.entities.Produit;
import com.groupeisi.company.entities.Vente;
import com.groupeisi.company.exception.BusinessException;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.VenteMapper;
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
@DisplayName("Tests du VenteService")
class VenteServiceTest {

    @Mock
    private VenteRepository venteRepository;

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private VenteMapper venteMapper;

    @InjectMocks
    private VenteServiceImpl venteService;

    private Produit produit;
    private Vente vente;
    private VenteDto venteDto;

    @BeforeEach
    void setUp() {
        produit = Produit.builder()
                .id(1L)
                .ref("PROD-001")
                .name("Tablette")
                .stock(20.0)
                .build();

        vente = Vente.builder()
                .id(1L)
                .dateP(new Date())
                .quantity(5.0)
                .produit(produit)
                .build();

        venteDto = VenteDto.builder()
                .id(1L)
                .dateP(new Date())
                .quantity(5.0)
                .produitId(1L)
                .produitRef("PROD-001")
                .produitName("Tablette")
                .build();
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("Doit retourner toutes les ventes")
        void shouldReturnAllVentes() {
            when(venteRepository.findAll()).thenReturn(List.of(vente));
            when(venteMapper.toDtoList(anyList())).thenReturn(List.of(venteDto));

            List<VenteDto> result = venteService.findAll();

            assertThat(result).hasSize(1);
            verify(venteRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("Doit retourner la vente par son id")
        void shouldReturnVenteById() {
            when(venteRepository.findById(1L)).thenReturn(Optional.of(vente));
            when(venteMapper.toDto(vente)).thenReturn(venteDto);

            VenteDto result = venteService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si vente inexistante")
        void shouldThrowWhenVenteNotFound() {
            when(venteRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> venteService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("Doit enregistrer la vente et décrémenter le stock")
        void shouldSaveVenteAndDecrementStock() {
            double stockInitial = produit.getStock(); // 20.0
            double quantiteVente = venteDto.getQuantity(); // 5.0

            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
            when(venteMapper.toEntity(venteDto)).thenReturn(vente);
            when(venteRepository.save(any(Vente.class))).thenReturn(vente);
            when(venteMapper.toDto(vente)).thenReturn(venteDto);

            venteService.save(venteDto);

            // Le stock doit être diminué
            assertThat(produit.getStock()).isEqualTo(stockInitial - quantiteVente);
            verify(produitRepository).save(produit);
            verify(venteRepository).save(any(Vente.class));
        }

        @Test
        @DisplayName("Doit lever BusinessException si stock insuffisant")
        void shouldThrowBusinessExceptionWhenStockInsuffisant() {
            venteDto.setQuantity(100.0); // Quantité supérieure au stock (20.0)
            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));

            assertThatThrownBy(() -> venteService.save(venteDto))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Stock insuffisant");

            verify(venteRepository, never()).save(any());
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si le produit n'existe pas")
        void shouldThrowWhenProduitNotFound() {
            when(produitRepository.findById(99L)).thenReturn(Optional.empty());
            venteDto.setProduitId(99L);

            assertThatThrownBy(() -> venteService.save(venteDto))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Doit accepter la vente si quantité égale au stock")
        void shouldAllowSaleWhenQuantityEqualsStock() {
            venteDto.setQuantity(20.0); // Exactement le stock disponible

            when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
            when(venteMapper.toEntity(venteDto)).thenReturn(vente);
            when(venteRepository.save(any(Vente.class))).thenReturn(vente);
            when(venteMapper.toDto(vente)).thenReturn(venteDto);

            assertThatCode(() -> venteService.save(venteDto)).doesNotThrowAnyException();
            assertThat(produit.getStock()).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("Doit supprimer la vente existante")
        void shouldDeleteVente() {
            when(venteRepository.existsById(1L)).thenReturn(true);
            doNothing().when(venteRepository).deleteById(1L);

            assertThatCode(() -> venteService.delete(1L)).doesNotThrowAnyException();
            verify(venteRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Doit lever ResourceNotFoundException si vente inexistante")
        void shouldThrowWhenVenteNotFoundOnDelete() {
            when(venteRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> venteService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
