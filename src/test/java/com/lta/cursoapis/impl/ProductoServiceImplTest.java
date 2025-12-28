package com.lta.cursoapis.impl;

import com.lta.cursoapis.dto.ProductoDTO;
import com.lta.cursoapis.entity.Categoria;
import com.lta.cursoapis.entity.Producto;
import com.lta.cursoapis.enums.EstadoProducto;
import com.lta.cursoapis.exceptions.BadRequestException;
import com.lta.cursoapis.exceptions.ResourceNotFoundException;
import com.lta.cursoapis.mapper.ProductoMapper;
import com.lta.cursoapis.repository.CategoriaRepository;
import com.lta.cursoapis.repository.ProductoRepository;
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
 * Pruebas unitarias para ProductoServiceImpl
 *
 * @ExtendWith(MockitoExtension.class) - Habilita el uso de Mockito
 * @Mock - Crea objetos simulados (mocks) de las dependencias
 * @InjectMocks - Inyecta los mocks en la clase bajo prueba
 */
@ExtendWith(MockitoExtension.class)
public class ProductoServiceImplTest {
    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoServiceImpl productoService;

    // Variables compartidas entre pruebas
    private Categoria categoria;
    private Producto producto;
    private ProductoDTO productoDTO;

    /**
     * Se ejecuta ANTES de cada prueba
     * Aquí inicializamos los objetos comunes
     */
    @BeforeEach
    void setUp() {
        // Crear una categoría de ejemplo
        categoria = new Categoria();
        categoria.setIdCategoria(1L);
        categoria.setNombreCategoria("Electrónicos");

        // Crear un producto de ejemplo
        producto = new Producto();
        producto.setIdProducto(1L);
        producto.setNombreProducto("Laptop HP");
        producto.setDescripcion("Laptop de alta gama");
        producto.setPrecio(1500.0);
        producto.setCantidad(10);
        producto.setEstadoProducto(EstadoProducto.DISPONIBLE);
        producto.setCategoria(categoria);

        // Crear un ProductoDTO de ejemplo
        productoDTO = new ProductoDTO();
        productoDTO.setIdProducto(1L);
        productoDTO.setNombreProducto("Laptop HP");
        productoDTO.setDescripcion("Laptop de alta gama");
        productoDTO.setPrecio(1500.0);
        productoDTO.setCantidad(10);
        productoDTO.setEstado(EstadoProducto.DISPONIBLE);
        productoDTO.setCategoria(categoria);
    }

    // ==================== PRUEBAS PARA registrarProducto ====================

    @Test
    @DisplayName("Debería registrar un producto exitosamente")
    void deberiaRegistrarProductoExitosamente() {
        // ARRANGE (Preparar) - Configuramos el comportamiento de los mocks
        Long categoriaId = 1L;

        when(categoriaRepository.findById(categoriaId))
                .thenReturn(Optional.of(categoria));
        when(productoMapper.toEntity(productoDTO))
                .thenReturn(producto);
        when(productoRepository.save(any(Producto.class)))
                .thenReturn(producto);
        when(productoMapper.toDto(producto))
                .thenReturn(productoDTO);

        // ACT (Actuar) - Ejecutamos el método que queremos probar
        ProductoDTO resultado = productoService.registrarProducto(categoriaId, productoDTO);

        // ASSERT (Afirmar) - Verificamos que el resultado sea el esperado
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombreProducto()).isEqualTo("Laptop HP");
        assertThat(resultado.getPrecio()).isEqualTo(1500.0);

        // Verificamos que se llamaron los métodos necesarios
        verify(categoriaRepository).findById(categoriaId);
        verify(productoRepository).save(any(Producto.class));
        verify(productoMapper).toDto(producto);
    }

    @Test
    @DisplayName("Debería lanzar excepción cuando la categoría no existe")
    void deberiaLanzarExcepcionCuandoCategoriaNoExiste() {
        // ARRANGE
        Long categoriaId = 99L;
        when(categoriaRepository.findById(categoriaId))
                .thenReturn(Optional.empty());

        // ACT & ASSERT - Verificamos que se lance la excepción correcta
        assertThatThrownBy(() ->
                productoService.registrarProducto(categoriaId, productoDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Categoria con ID " + categoriaId + " no encontrada");

        // Verificamos que NO se intentó guardar el producto
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("Debería lanzar excepción cuando el precio es null")
    void deberiaLanzarExcepcionCuandoPrecioEsNull() {
        // ARRANGE
        Long categoriaId = 1L;
        productoDTO.setPrecio(null);

        when(categoriaRepository.findById(categoriaId))
                .thenReturn(Optional.of(categoria));

        // ACT & ASSERT
        assertThatThrownBy(() ->
                productoService.registrarProducto(categoriaId, productoDTO))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("El precio del producto debe ser mayor que 0");
    }

    @Test
    @DisplayName("Debería lanzar excepción cuando el precio es menor o igual a 0")
    void deberiaLanzarExcepcionCuandoPrecioEsCero() {
        // ARRANGE
        Long categoriaId = 1L;
        productoDTO.setPrecio(0.0);

        when(categoriaRepository.findById(categoriaId))
                .thenReturn(Optional.of(categoria));

        // ACT & ASSERT
        assertThatThrownBy(() ->
                productoService.registrarProducto(categoriaId, productoDTO))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("El precio del producto debe ser mayor que 0");
    }

    // ==================== PRUEBAS PARA listarProducto ====================

    @Test
    @DisplayName("Debería listar todos los productos")
    void deberiaListarTodosLosProductos() {
        // ARRANGE
        Producto producto2 = new Producto();
        producto2.setIdProducto(2L);
        producto2.setNombreProducto("Mouse Logitech");

        List<Producto> productos = Arrays.asList(producto, producto2);

        ProductoDTO productoDTO2 = new ProductoDTO();
        productoDTO2.setIdProducto(2L);
        productoDTO2.setNombreProducto("Mouse Logitech");

        when(productoRepository.findAll()).thenReturn(productos);
        when(productoMapper.toDto(producto)).thenReturn(productoDTO);
        when(productoMapper.toDto(producto2)).thenReturn(productoDTO2);

        // ACT
        List<ProductoDTO> resultado = productoService.listarProducto();

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombreProducto()).isEqualTo("Laptop HP");
        assertThat(resultado.get(1).getNombreProducto()).isEqualTo("Mouse Logitech");

        verify(productoRepository).findAll();
    }

    @Test
    @DisplayName("Debería retornar lista vacía cuando no hay productos")
    void deberiaRetornarListaVaciaCuandoNoHayProductos() {
        // ARRANGE
        when(productoRepository.findAll()).thenReturn(Arrays.asList());

        // ACT
        List<ProductoDTO> resultado = productoService.listarProducto();

        // ASSERT
        assertThat(resultado).isEmpty();
    }

    // ==================== PRUEBAS PARA buscarPorId ====================

    @Test
    @DisplayName("Debería encontrar producto por ID")
    void deberiaEncontrarProductoPorId() {
        // ARRANGE
        Long idProducto = 1L;
        when(productoRepository.findById(idProducto))
                .thenReturn(Optional.of(producto));
        when(productoMapper.toDto(producto))
                .thenReturn(productoDTO);

        // ACT
        Optional<ProductoDTO> resultado = productoService.buscarPorId(idProducto);

        // ASSERT
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getIdProducto()).isEqualTo(idProducto);
        assertThat(resultado.get().getNombreProducto()).isEqualTo("Laptop HP");
    }

    @Test
    @DisplayName("Debería retornar Optional vacío cuando producto no existe")
    void deberiaRetornarOptionalVacioCuandoProductoNoExiste() {
        // ARRANGE
        Long idProducto = 99L;
        when(productoRepository.findById(idProducto))
                .thenReturn(Optional.empty());

        // ACT
        Optional<ProductoDTO> resultado = productoService.buscarPorId(idProducto);

        // ASSERT
        assertThat(resultado).isEmpty();
    }

    // ==================== PRUEBAS PARA actualizarProducto ====================

    @Test
    @DisplayName("Debería actualizar producto exitosamente")
    void deberiaActualizarProductoExitosamente() {
        // ARRANGE
        Long idProducto = 1L;
        ProductoDTO productoActualizadoDTO = new ProductoDTO();
        productoActualizadoDTO.setNombreProducto("Laptop HP Actualizada");
        productoActualizadoDTO.setDescripcion("Nueva descripción");
        productoActualizadoDTO.setPrecio(1800.0);
        productoActualizadoDTO.setCantidad(15);
        productoActualizadoDTO.setEstado(EstadoProducto.NO_DISPONIBLE);

        when(productoRepository.findByIdProducto(idProducto))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class)))
                .thenReturn(producto);
        when(productoMapper.toDto(producto))
                .thenReturn(productoActualizadoDTO);

        // ACT
        ProductoDTO resultado = productoService.actualizarProducto(idProducto, productoActualizadoDTO);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombreProducto()).isEqualTo("Laptop HP Actualizada");
        assertThat(resultado.getPrecio()).isEqualTo(1800.0);

        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    @DisplayName("Debería lanzar excepción al actualizar producto inexistente")
    void deberiaLanzarExcepcionAlActualizarProductoInexistente() {
        // ARRANGE
        Long idProducto = 99L;
        when(productoRepository.findByIdProducto(idProducto))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() ->
                productoService.actualizarProducto(idProducto, productoDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Producto con ID " + idProducto + " no encontrado");
    }

    // ==================== PRUEBAS PARA eliminarProducto ====================

    @Test
    @DisplayName("Debería eliminar producto exitosamente")
    void deberiaEliminarProductoExitosamente() {
        // ARRANGE
        Long idProducto = 1L;
        when(productoRepository.findByIdProducto(idProducto))
                .thenReturn(Optional.of(producto));
        doNothing().when(productoRepository).deleteById(idProducto);

        // ACT
        productoService.eliminarProducto(idProducto);

        // ASSERT
        verify(productoRepository).findByIdProducto(idProducto);
        verify(productoRepository).deleteById(idProducto);
    }

    @Test
    @DisplayName("Debería lanzar excepción al eliminar producto inexistente")
    void deberiaLanzarExcepcionAlEliminarProductoInexistente() {
        // ARRANGE
        Long idProducto = 99L;
        when(productoRepository.findByIdProducto(idProducto))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() ->
                productoService.eliminarProducto(idProducto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productoRepository, never()).deleteById(anyLong());
    }

    // ==================== PRUEBAS PARA cambiarEstadoProducto ====================

    @Test
    @DisplayName("Debería cambiar estado de producto exitosamente")
    void deberiaCambiarEstadoProductoExitosamente() {
        // ARRANGE
        Long idProducto = 1L;
        EstadoProducto nuevoEstado = EstadoProducto.NO_DISPONIBLE;

        when(productoRepository.findByIdProducto(idProducto))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class)))
                .thenReturn(producto);
        when(productoMapper.toDto(producto))
                .thenReturn(productoDTO);

        // ACT
        ProductoDTO resultado = productoService.cambiarEstadoProducto(idProducto, nuevoEstado);

        // ASSERT
        assertThat(resultado).isNotNull();
        verify(productoRepository).save(any(Producto.class));
    }

    // ==================== PRUEBAS PARA obtenerProductosPorEstado ====================

    @Test
    @DisplayName("Debería obtener productos por estado")
    void deberiaObtenerProductosPorEstado() {
        // ARRANGE
        EstadoProducto estado = EstadoProducto.DISPONIBLE;
        List<Producto> productos = Arrays.asList(producto);

        when(productoRepository.findByEstadoProducto(estado))
                .thenReturn(productos);
        when(productoMapper.toDto(producto))
                .thenReturn(productoDTO);

        // ACT
        List<ProductoDTO> resultado = productoService.obtenerProductosPorEstado(estado);

        // ASSERT
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getEstado()).isEqualTo(EstadoProducto.DISPONIBLE);
    }

    // ==================== PRUEBAS PARA obtenerProductosPorCategoria ====================

    @Test
    @DisplayName("Debería obtener productos por categoría")
    void deberiaObtenerProductosPorCategoria() {
        // ARRANGE
        Long categoriaId = 1L;
        List<Producto> productos = Arrays.asList(producto);

        when(productoRepository.findByCategoriaIdCategoria(categoriaId))
                .thenReturn(productos);

        // ACT
        List<Producto> resultado = productoService.obtenerProductosPorCategoria(categoriaId);

        // ASSERT
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCategoria().getIdCategoria()).isEqualTo(categoriaId);
        verify(productoRepository).findByCategoriaIdCategoria(categoriaId);
    }
}
