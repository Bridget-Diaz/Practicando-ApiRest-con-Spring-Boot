package com.lta.cursoapis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lta.cursoapis.dto.ProductoDTO;
import com.lta.cursoapis.entity.Categoria;
import com.lta.cursoapis.enums.EstadoProducto;
import com.lta.cursoapis.exceptions.ResourceNotFoundException;
import com.lta.cursoapis.repository.CategoriaRepository;
import com.lta.cursoapis.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para ProductoController
 *
 * @WebMvcTest - Configura solo la capa web (controllers)
 * @MockitoBean - Simula las dependencias del controller
 * MockMvc - Permite hacer peticiones HTTP simuladas
 */
@WebMvcTest(ProductoController.class)
public class ProductoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductoDTO productoDTO;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNombreCategoria("Electrónicos");

        productoDTO = new ProductoDTO();
        productoDTO.setIdProducto(1L);
        productoDTO.setNombreProducto("Laptop HP");
        productoDTO.setDescripcion("Laptop de alta gama");
        productoDTO.setPrecio(1500.0);
        productoDTO.setCantidad(10);
        productoDTO.setEstado(EstadoProducto.DISPONIBLE);
        productoDTO.setCategoria(categoria);
    }

    // ==================== PRUEBAS PARA POST /api/productos/registrar/{categoriaId} ====================

    @Test
    void deberiaRegistrarProductoExitosamente() throws Exception {
        // ARRANGE
        Long categoriaId = 1L;
        when(productoService.registrarProducto(eq(categoriaId), any(ProductoDTO.class)))
                .thenReturn(productoDTO);

        // ACT & ASSERT
        mockMvc.perform(post("/api/productos/registrar/{categoriaId}", categoriaId)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .param("nombreProducto", "Laptop HP")
                        .param("descripcion", "Laptop de alta gama")
                        .param("precio", "1500.0")
                        .param("cantidad", "10")
                        .param("estado", "DISPONIBLE"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreProducto").value("Laptop HP"))
                .andExpect(jsonPath("$.precio").value(1500.0));

        verify(productoService).registrarProducto(eq(categoriaId), any(ProductoDTO.class));
    }

    // ==================== PRUEBAS PARA GET /api/productos ====================

    @Test
    void deberiaListarTodosLosProductos() throws Exception {
        // ARRANGE
        ProductoDTO producto2 = new ProductoDTO();
        producto2.setIdProducto(2L);
        producto2.setNombreProducto("Mouse Logitech");
        producto2.setPrecio(50.0);
        producto2.setCantidad(20);
        producto2.setEstado(EstadoProducto.DISPONIBLE);

        when(productoService.listarProducto())
                .thenReturn(Arrays.asList(productoDTO, producto2));

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombreProducto").value("Laptop HP"))
                .andExpect(jsonPath("$[1].nombreProducto").value("Mouse Logitech"));
    }

    // ==================== PRUEBAS PARA GET /api/productos/buscar/id/{idProducto} ====================

    @Test
    void deberiaBuscarProductoPorIdExitosamente() throws Exception {
        // ARRANGE
        Long idProducto = 1L;
        when(productoService.buscarPorId(idProducto))
                .thenReturn(Optional.of(productoDTO));

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/buscar/id/{idProducto}", idProducto))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProducto").value(1))
                .andExpect(jsonPath("$.nombreProducto").value("Laptop HP"));
    }

    @Test
    void deberiaRetornar404CuandoProductoNoExiste() throws Exception {
        // ARRANGE
        Long idProducto = 99L;
        when(productoService.buscarPorId(idProducto))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/buscar/id/{idProducto}", idProducto))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Producto no encontrado")));
    }

    // ==================== PRUEBAS PARA GET /api/productos/buscar/nombre/{nombre} ====================

    @Test
    void deberiaBuscarProductoPorNombreExitosamente() throws Exception {
        // ARRANGE
        String nombre = "Laptop HP";
        when(productoService.buscarPorNombre(nombre))
                .thenReturn(Optional.of(productoDTO));

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/buscar/nombre/{nombre}", nombre))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProducto").value("Laptop HP"));
    }

    // ==================== PRUEBAS PARA PUT /api/productos/actualizar/{idProducto} ====================

    @Test
    void deberiaActualizarProductoExitosamente() throws Exception {
        // ARRANGE
        Long idProducto = 1L;
        ProductoDTO productoActualizado = new ProductoDTO();
        productoActualizado.setIdProducto(idProducto);
        productoActualizado.setNombreProducto("Laptop HP Actualizada");
        productoActualizado.setDescripcion("Nueva descripción");
        productoActualizado.setPrecio(1800.0);
        productoActualizado.setCantidad(15);
        productoActualizado.setEstado(EstadoProducto.DISPONIBLE);

        when(productoService.actualizarProducto(eq(idProducto), any(ProductoDTO.class)))
                .thenReturn(productoActualizado);

        // ACT & ASSERT
        mockMvc.perform(put("/api/productos/actualizar/{idProducto}", idProducto)
                        .param("nombreProducto", "Laptop HP Actualizada")
                        .param("descripcion", "Nueva descripción")
                        .param("precio", "1800.0")
                        .param("cantidad", "15")
                        .param("estado", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProducto").value("Laptop HP Actualizada"))
                .andExpect(jsonPath("$.precio").value(1800.0));
    }

    @Test
    void deberiaRetornar404AlActualizarProductoInexistente() throws Exception {
        // ARRANGE
        Long idProducto = 99L;
        when(productoService.actualizarProducto(eq(idProducto), any(ProductoDTO.class)))
                .thenThrow(new ResourceNotFoundException("Producto con ID " + idProducto + " no encontrado"));

        // ACT & ASSERT
        mockMvc.perform(put("/api/productos/actualizar/{idProducto}", idProducto)
                        .param("nombreProducto", "Laptop HP")
                        .param("descripcion", "Descripción")
                        .param("precio", "1500.0")
                        .param("cantidad", "10")
                        .param("estado", "DISPONIBLE"))
                .andExpect(status().isNotFound());
    }

    // ==================== PRUEBAS PARA DELETE /api/productos/{idProducto} ====================

    @Test
    void deberiaEliminarProductoExitosamente() throws Exception {
        // ARRANGE
        Long idProducto = 1L;
        doNothing().when(productoService).eliminarProducto(idProducto);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/productos/{idProducto}", idProducto))
                .andExpect(status().isNoContent());

        verify(productoService).eliminarProducto(idProducto);
    }

    @Test
    void deberiaRetornar404AlEliminarProductoInexistente() throws Exception {
        // ARRANGE
        Long idProducto = 99L;
        doThrow(new ResourceNotFoundException("Producto con ID " + idProducto + " no encontrado"))
                .when(productoService).eliminarProducto(idProducto);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/productos/{idProducto}", idProducto))
                .andExpect(status().isNotFound());
    }

    // ==================== PRUEBAS PARA PUT /api/productos/estado/{idProducto} ====================

    @Test
    void deberiaCambiarEstadoProductoExitosamente() throws Exception {
        // ARRANGE
        Long idProducto = 1L;
        productoDTO.setEstado(EstadoProducto.NO_DISPONIBLE);

        when(productoService.cambiarEstadoProducto(idProducto, EstadoProducto.NO_DISPONIBLE))
                .thenReturn(productoDTO);

        // ACT & ASSERT
        mockMvc.perform(put("/api/productos/estado/{idProducto}", idProducto)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"NO_DISPONIBLE\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NO_DISPONIBLE"));
    }

    // ==================== PRUEBAS PARA GET /api/productos/estado/{estado} ====================

    @Test
    void deberiaListarProductosPorEstado() throws Exception {
        // ARRANGE
        when(productoService.obtenerProductosPorEstado(EstadoProducto.DISPONIBLE))
                .thenReturn(Arrays.asList(productoDTO));

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/estado/{estado}", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"));
    }

    // ==================== PRUEBAS PARA GET /api/productos/categoria/{categoriaId} ====================

    @Test
    void deberiaObtenerProductosPorCategoria() throws Exception {
        // ARRANGE
        Long categoriaId = 1L;
        when(categoriaRepository.existsById(categoriaId)).thenReturn(true);
        when(productoService.obtenerProductosPorCategoria(categoriaId))
                .thenReturn(Arrays.asList());

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/categoria/{idcategoria}", categoriaId))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoCategoriaNoExiste() throws Exception {
        // ARRANGE
        Long categoriaId = 99L;
        when(categoriaRepository.existsById(categoriaId)).thenReturn(false);

        // ACT & ASSERT
        mockMvc.perform(get("/api/productos/categoria/{idcategoria}", categoriaId))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Categoría no existente")));
    }
}
