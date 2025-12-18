package com.lta.cursoapis.service;

import com.lta.cursoapis.dto.ProductoDTO;
import com.lta.cursoapis.entity.Producto;
import com.lta.cursoapis.enums.EstadoProducto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    //Nuevo metodo para registrar una lista
    List<Producto> registrarProductos(List<Producto> productos);


    ProductoDTO registrarProducto(Long categoriaId, ProductoDTO productoDTO);

    List<ProductoDTO> listarProducto();

    Optional<ProductoDTO> buscarPorNombre(String nombre);

    Optional<ProductoDTO> buscarPorId(Long idProducto);

    ProductoDTO actualizarProducto(Long idProducto, ProductoDTO productoDTO);

    void eliminarProducto(Long idProducto);

    ProductoDTO cambiarEstadoProducto(Long idProducto, EstadoProducto nuevoEstadoProducto);

    List<ProductoDTO> obtenerProductosPorEstado(EstadoProducto estadoProducto);

    //Obtener todos los productos por categoria
    List<Producto> obtenerProductosPorCategoria(Long categoriaId);
}
