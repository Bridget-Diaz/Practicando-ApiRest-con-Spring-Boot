package com.lta.cursoapis.impl;

import com.lta.cursoapis.dto.CategoriaDTO;
import com.lta.cursoapis.entity.Categoria;
import com.lta.cursoapis.exceptions.BadRequestException;
import com.lta.cursoapis.exceptions.ResourceNotFoundException;
import com.lta.cursoapis.mapper.CategoriaMapper;
import com.lta.cursoapis.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para CategoriaServiceImpl
 */
@ExtendWith(MockitoExtension.class)
public class CategoriaServiceImplTest {
    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private CategoriaMapper categoriaMapper;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria;
    private CategoriaDTO categoriaDTO;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNombreCategoria("Electrónicos");

        categoriaDTO = new CategoriaDTO();
        categoriaDTO.setIdCategoria(1L);
        categoriaDTO.setNombreCategoria("Electrónicos");
    }

    // ==================== PRUEBAS PARA crearCategoria ====================

    @Test
    @DisplayName("Debería crear categoría exitosamente")
    void deberiaCrearCategoriaExitosamente() {
        // ARRANGE
        when(categoriaRepository.existsByNombreCategoria(categoriaDTO.getNombreCategoria()))
                .thenReturn(false);
        when(categoriaMapper.toEntity(categoriaDTO))
                .thenReturn(categoria);
        when(categoriaRepository.save(any(Categoria.class)))
                .thenReturn(categoria);
        when(categoriaMapper.toDto(categoria))
                .thenReturn(categoriaDTO);

        // ACT
        CategoriaDTO resultado = categoriaService.crearCategoria(categoriaDTO);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombreCategoria()).isEqualTo("Electrónicos");

        verify(categoriaRepository).existsByNombreCategoria(categoriaDTO.getNombreCategoria());
        verify(categoriaRepository).save(any(Categoria.class));
        verify(categoriaMapper).toDto(categoria);
    }

    @Test
    @DisplayName("Debería lanzar excepción cuando categoría ya existe")
    void deberiaLanzarExcepcionCuandoCategoriaYaExiste() {
        // ARRANGE
        when(categoriaRepository.existsByNombreCategoria(categoriaDTO.getNombreCategoria()))
                .thenReturn(true);

        // ACT & ASSERT
        assertThatThrownBy(() ->
                categoriaService.crearCategoria(categoriaDTO))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Ya existe una categoria con ese nombre");

        // Verificamos que NO se intentó guardar
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    // ==================== PRUEBAS PARA listarCategoria ====================

    @Test
    @DisplayName("Debería listar todas las categorías")
    void deberiaListarTodasLasCategorias() {
        // ARRANGE
        Categoria categoria2 = new Categoria();
        categoria2.setIdCategoria(2L);
        categoria2.setNombreCategoria("Ropa");

        CategoriaDTO categoriaDTO2 = new CategoriaDTO();
        categoriaDTO2.setIdCategoria(2L);
        categoriaDTO2.setNombreCategoria("Ropa");

        List<Categoria> categorias = Arrays.asList(categoria, categoria2);

        when(categoriaRepository.findAll()).thenReturn(categorias);
        when(categoriaMapper.toDto(categoria)).thenReturn(categoriaDTO);
        when(categoriaMapper.toDto(categoria2)).thenReturn(categoriaDTO2);

        // ACT
        List<CategoriaDTO> resultado = categoriaService.listarCategoria();

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombreCategoria()).isEqualTo("Electrónicos");
        assertThat(resultado.get(1).getNombreCategoria()).isEqualTo("Ropa");

        verify(categoriaRepository).findAll();
    }

    @Test
    @DisplayName("Debería retornar lista vacía cuando no hay categorías")
    void deberiaRetornarListaVaciaCuandoNoHayCategorias() {
        // ARRANGE
        when(categoriaRepository.findAll()).thenReturn(Arrays.asList());

        // ACT
        List<CategoriaDTO> resultado = categoriaService.listarCategoria();

        // ASSERT
        assertThat(resultado).isEmpty();
    }

    // ==================== PRUEBAS PARA obtenerCategoriaPorId ====================

    @Test
    @DisplayName("Debería obtener categoría por ID")
    void deberiaObtenerCategoriaPorId() {
        // ARRANGE
        Long idCategoria = 1L;
        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.of(categoria));
        when(categoriaMapper.toDto(categoria))
                .thenReturn(categoriaDTO);

        // ACT
        Optional<CategoriaDTO> resultado = categoriaService.obtenerCategoriaPorId(idCategoria);

        // ASSERT
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getIdCategoria()).isEqualTo(idCategoria);
        assertThat(resultado.get().getNombreCategoria()).isEqualTo("Electrónicos");

        verify(categoriaRepository).findById(idCategoria);
    }

    @Test
    @DisplayName("Debería retornar Optional vacío cuando categoría no existe")
    void deberiaRetornarOptionalVacioCuandoCategoriaNoExiste() {
        // ARRANGE
        Long idCategoria = 99L;
        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.empty());

        // ACT
        Optional<CategoriaDTO> resultado = categoriaService.obtenerCategoriaPorId(idCategoria);

        // ASSERT
        assertThat(resultado).isEmpty();
    }

    // ==================== PRUEBAS PARA actualizarCategoria ====================

    @Test
    @DisplayName("Debería actualizar categoría exitosamente")
    void deberiaActualizarCategoriaExitosamente() {
        // ARRANGE
        Long idCategoria = 1L;
        CategoriaDTO categoriaActualizadaDTO = new CategoriaDTO();
        categoriaActualizadaDTO.setNombreCategoria("Electrónicos Actualizados");

        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.of(categoria));
        when(categoriaRepository.save(any(Categoria.class)))
                .thenReturn(categoria);
        when(categoriaMapper.toDto(categoria))
                .thenReturn(categoriaActualizadaDTO);

        // ACT
        CategoriaDTO resultado = categoriaService.actualizarCategoria(idCategoria, categoriaActualizadaDTO);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombreCategoria()).isEqualTo("Electrónicos Actualizados");

        verify(categoriaRepository).findById(idCategoria);
        verify(categoriaRepository).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Debería lanzar excepción al actualizar categoría inexistente")
    void deberiaLanzarExcepcionAlActualizarCategoriaInexistente() {
        // ARRANGE
        Long idCategoria = 99L;
        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() ->
                categoriaService.actualizarCategoria(idCategoria, categoriaDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Categoria no encontrada");

        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    // ==================== PRUEBAS PARA eliminarCategoria ====================

    @Test
    @DisplayName("Debería eliminar categoría exitosamente")
    void deberiaEliminarCategoriaExitosamente() {
        // ARRANGE
        Long idCategoria = 1L;
        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.of(categoria));
        doNothing().when(categoriaRepository).deleteById(idCategoria);

        // ACT
        categoriaService.eliminarCategoria(idCategoria);

        // ASSERT
        verify(categoriaRepository).findById(idCategoria);
        verify(categoriaRepository).deleteById(idCategoria);
    }

    @Test
    @DisplayName("Debería lanzar excepción al eliminar categoría inexistente")
    void deberiaLanzarExcepcionAlEliminarCategoriaInexistente() {
        // ARRANGE
        Long idCategoria = 99L;
        when(categoriaRepository.findById(idCategoria))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() ->
                categoriaService.eliminarCategoria(idCategoria))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Categoria no encontrada para eliminar");

        verify(categoriaRepository, never()).deleteById(anyLong());
    }
}
