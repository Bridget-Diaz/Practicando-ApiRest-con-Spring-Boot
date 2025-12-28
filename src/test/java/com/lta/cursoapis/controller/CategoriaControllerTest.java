package com.lta.cursoapis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lta.cursoapis.dto.CategoriaDTO;
import com.lta.cursoapis.exceptions.BadRequestException;
import com.lta.cursoapis.exceptions.ResourceNotFoundException;
import com.lta.cursoapis.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para CategoriaController
 *
 * @WebMvcTest - Configura solo la capa web para probar el controller
 * @MockBean - Simula el servicio de categorías
 * MockMvc - Permite simular peticiones HTTP
 */
@WebMvcTest(CategoriaController.class)
public class CategoriaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoriaDTO categoriaDTO;

    @BeforeEach
    void setUp() {
        categoriaDTO = new CategoriaDTO();
        categoriaDTO.setIdCategoria(1L);
        categoriaDTO.setNombreCategoria("Electrónicos");
    }

    // ==================== PRUEBAS PARA POST /api/categorias ====================

    @Test
    @DisplayName("Debería crear categoría exitosamente")
    void deberiaCrearCategoriaExitosamente() throws Exception {
        // ARRANGE
        when(categoriaService.crearCategoria(any(CategoriaDTO.class)))
                .thenReturn(categoriaDTO);

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCategoria").value(1))
                .andExpect(jsonPath("$.nombreCategoria").value("Electrónicos"));

        verify(categoriaService).crearCategoria(any(CategoriaDTO.class));
    }

    @Test
    @DisplayName("Debería retornar 400 cuando categoría ya existe")
    void deberiaRetornar400CuandoCategoriaYaExiste() throws Exception {
        // ARRANGE
        when(categoriaService.crearCategoria(any(CategoriaDTO.class)))
                .thenThrow(new com.lta.cursoapis.exceptions.BadRequestException(
                        "Ya existe una categoria con ese nombre"));

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Solicitud Incorrecta"))
                .andExpect(jsonPath("$.errorDetails").value("Ya existe una categoria con ese nombre"));
    }

    @Test
    @DisplayName("Debería retornar 400 cuando nombre de categoría está vacío")
    void deberiaRetornar400CuandoNombreEstaVacio() throws Exception {
        // ARRANGE
        CategoriaDTO categoriaSinNombre = new CategoriaDTO();
        categoriaSinNombre.setNombreCategoria("");

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaSinNombre)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debería retornar 400 cuando nombre es muy corto")
    void deberiaRetornar400CuandoNombreEsMuyCorto() throws Exception {
        // ARRANGE
        CategoriaDTO categoriaNombreCorto = new CategoriaDTO();
        categoriaNombreCorto.setNombreCategoria("AB"); // menos de 3 caracteres

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaNombreCorto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debería retornar 400 cuando nombre es muy largo")
    void deberiaRetornar400CuandoNombreEsMuyLargo() throws Exception {
        // ARRANGE
        CategoriaDTO categoriaNombreLargo = new CategoriaDTO();
        categoriaNombreLargo.setNombreCategoria("A".repeat(51)); // más de 50 caracteres

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaNombreLargo)))
                .andExpect(status().isBadRequest());
    }

    // ==================== PRUEBAS PARA GET /api/categorias ====================

    @Test
    @DisplayName("Debería listar todas las categorías")
    void deberiaListarTodasLasCategorias() throws Exception {
        // ARRANGE
        CategoriaDTO categoria2 = new CategoriaDTO();
        categoria2.setIdCategoria(2L);
        categoria2.setNombreCategoria("Ropa");

        CategoriaDTO categoria3 = new CategoriaDTO();
        categoria3.setIdCategoria(3L);
        categoria3.setNombreCategoria("Alimentos");

        when(categoriaService.listarCategoria())
                .thenReturn(Arrays.asList(categoriaDTO, categoria2, categoria3));

        // ACT & ASSERT
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].nombreCategoria").value("Electrónicos"))
                .andExpect(jsonPath("$[1].nombreCategoria").value("Ropa"))
                .andExpect(jsonPath("$[2].nombreCategoria").value("Alimentos"));

        verify(categoriaService).listarCategoria();
    }

    @Test
    @DisplayName("Debería retornar lista vacía cuando no hay categorías")
    void deberiaRetornarListaVaciaCuandoNoHayCategorias() throws Exception {
        // ARRANGE
        when(categoriaService.listarCategoria())
                .thenReturn(Arrays.asList());

        // ACT & ASSERT
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ==================== PRUEBAS PARA GET /api/categorias/{idCategoria} ====================

    @Test
    @DisplayName("Debería obtener categoría por ID exitosamente")
    void deberiaObtenerCategoriaPorIdExitosamente() throws Exception {
        // ARRANGE
        Long idCategoria = 1L;
        when(categoriaService.obtenerCategoriaPorId(idCategoria))
                .thenReturn(Optional.of(categoriaDTO));

        // ACT & ASSERT
        mockMvc.perform(get("/api/categorias/{idCategoria}", idCategoria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoria").value(1))
                .andExpect(jsonPath("$.nombreCategoria").value("Electrónicos"));

        verify(categoriaService).obtenerCategoriaPorId(idCategoria);
    }

    @Test
    @DisplayName("Debería retornar 404 cuando categoría no existe")
    void deberiaRetornar404CuandoCategoriaNoExiste() throws Exception {
        // ARRANGE
        Long idCategoria = 99L;
        when(categoriaService.obtenerCategoriaPorId(idCategoria))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        mockMvc.perform(get("/api/categorias/{idCategoria}", idCategoria))
                .andExpect(status().isNotFound());

        verify(categoriaService).obtenerCategoriaPorId(idCategoria);
    }

    // ==================== PRUEBAS PARA PUT /api/categorias/{idCategoria} ====================

    @Test
    @DisplayName("Debería actualizar categoría exitosamente")
    void deberiaActualizarCategoriaExitosamente() throws Exception {
        // ARRANGE
        Long idCategoria = 1L;
        CategoriaDTO categoriaActualizada = new CategoriaDTO();
        categoriaActualizada.setIdCategoria(idCategoria);
        categoriaActualizada.setNombreCategoria("Electrónicos Actualizados");

        when(categoriaService.actualizarCategoria(eq(idCategoria), any(CategoriaDTO.class)))
                .thenReturn(categoriaActualizada);

        // ACT & ASSERT
        mockMvc.perform(put("/api/categorias/{idCategoria}", idCategoria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaActualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoria").value(1))
                .andExpect(jsonPath("$.nombreCategoria").value("Electrónicos Actualizados"));

        verify(categoriaService).actualizarCategoria(eq(idCategoria), any(CategoriaDTO.class));
    }

    @Test
    @DisplayName("Debería retornar 404 al actualizar categoría inexistente")
    void deberiaRetornar404AlActualizarCategoriaInexistente() throws Exception {
        // ARRANGE
        Long idCategoria = 99L;
        when(categoriaService.actualizarCategoria(eq(idCategoria), any(CategoriaDTO.class)))
                .thenThrow(new ResourceNotFoundException("Categoria no encontrada"));

        // ACT & ASSERT
        mockMvc.perform(put("/api/categorias/{idCategoria}", idCategoria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDTO)))
                .andExpect(status().isNotFound());

        verify(categoriaService).actualizarCategoria(eq(idCategoria), any(CategoriaDTO.class));
    }

    // ==================== PRUEBAS PARA DELETE /api/categorias/{idCategoria} ====================

    @Test
    @DisplayName("Debería eliminar categoría exitosamente")
    void deberiaEliminarCategoriaExitosamente() throws Exception {
        // ARRANGE
        Long idCategoria = 1L;
        doNothing().when(categoriaService).eliminarCategoria(idCategoria);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/categorias/{idCategoria}", idCategoria))
                .andExpect(status().isNoContent());

        verify(categoriaService).eliminarCategoria(idCategoria);
    }

    @Test
    @DisplayName("Debería retornar 404 al eliminar categoría inexistente")
    void deberiaRetornar404AlEliminarCategoriaInexistente() throws Exception {
        // ARRANGE
        Long idCategoria = 99L;
        doThrow(new ResourceNotFoundException("Categoria no encontrada para eliminar"))
                .when(categoriaService).eliminarCategoria(idCategoria);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/categorias/{idCategoria}", idCategoria))
                .andExpect(status().isNotFound());

        verify(categoriaService).eliminarCategoria(idCategoria);
    }

    // ==================== PRUEBAS ADICIONALES DE VALIDACIÓN ====================

    @Test
    @DisplayName("Debería retornar 400 cuando el body está vacío en POST")
    void deberiaRetornar400CuandoBodyEstaVacioEnPost() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debería retornar 400 cuando el body está vacío en PUT")
    void deberiaRetornar400CuandoBodyEstaVacioEnPut() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(put("/api/categorias/{idCategoria}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debería aceptar categoría con nombre de exactamente 3 caracteres")
    void deberiaAceptarCategoriaCon3Caracteres() throws Exception {
        // ARRANGE
        CategoriaDTO categoriaNombre3 = new CategoriaDTO();
        categoriaNombre3.setNombreCategoria("ABC");

        when(categoriaService.crearCategoria(any(CategoriaDTO.class)))
                .thenReturn(categoriaNombre3);

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaNombre3)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Debería aceptar categoría con nombre de exactamente 50 caracteres")
    void deberiaAceptarCategoriaCon50Caracteres() throws Exception {
        // ARRANGE
        CategoriaDTO categoriaNombre50 = new CategoriaDTO();
        categoriaNombre50.setNombreCategoria("A".repeat(50));

        when(categoriaService.crearCategoria(any(CategoriaDTO.class)))
                .thenReturn(categoriaNombre50);

        // ACT & ASSERT
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaNombre50)))
                .andExpect(status().isCreated());
    }
}
