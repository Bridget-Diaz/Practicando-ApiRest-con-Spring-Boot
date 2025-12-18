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
import com.lta.cursoapis.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private ProductoMapper productoMapper;
    //Implementación del nuevo metodo
    @Override
    public List<Producto> registrarProductos(List<Producto> productos) {
        //JpaRepository tiene un metodo nativo para guardar una colección
        return productoRepository.saveAll(productos);
    }

    @Override
    public ProductoDTO registrarProducto(Long categoriaId, ProductoDTO productoDTO) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria con ID " + categoriaId + " no encontrada"));

        if(productoDTO.getPrecio() == null || productoDTO.getPrecio() <= 0){
            throw new BadRequestException("El precio del producto debe ser mayor que 0");
        }

        Producto producto = productoMapper.toEntity(productoDTO);
        producto.setCategoria(categoria);

        Producto productoGuardado = productoRepository.save(producto);
        return productoMapper.toDto(producto);
    }

    @Override
    public List<ProductoDTO> listarProducto() {
        List<Producto> productos = productoRepository.findAll();
        return productos.stream()//transformarlo a un flujo de datos
                .map(productoMapper::toDto)
                .toList();
    }

    @Override
    public Optional<ProductoDTO> buscarPorNombre(String nombre) {
        Optional<Producto> producto = productoRepository.findByNombreProducto(nombre);
        return producto.map(productoMapper::toDto);
    }

    @Override
    public Optional<ProductoDTO> buscarPorId(Long idProducto) {
        Optional<Producto> producto = productoRepository.findById(idProducto);
        return producto.map(productoMapper::toDto);
    }

    @Override
   // @SneakyThrows //esta anotacion es de lombok y normalmente se hace asi: public Producto actualizarProducto(Long idProducto, Producto producto) throws Exception{} y tambien colocarlo en el repositorio
                    //no se declara un trows ni colocar try cach. Lo que hace es lanzar o permitir una excepcion sin delcararla ni capturarla explicitamente.
                    //se usa en .orElseThrow(() -> new Exception("")); y cuando es una excepcion persoalizada ya no se usa.
    public ProductoDTO actualizarProducto(Long idProducto, ProductoDTO productoDTO) {
        Producto productoExistente = productoRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto con ID " + idProducto + " no encontrado"));
        productoExistente.setNombreProducto(productoDTO.getNombreProducto());
        productoExistente.setDescripcion(productoDTO.getDescripcion());
        productoExistente.setPrecio(productoDTO.getPrecio());
        productoExistente.setCantidad(productoDTO.getCantidad());
        productoExistente.setEstadoProducto(productoDTO.getEstado());

        if(productoDTO.getCategoria() != null && productoDTO.getCategoria().getIdCategoria() != null){
            Categoria categoria = categoriaRepository.findById(productoDTO.getCategoria().getIdCategoria())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada"));
            productoExistente.setCategoria(categoria);
        }

        Producto productoActualizado = productoRepository.save(productoExistente);
        return productoMapper.toDto(productoActualizado);
    }

    @Override
    public void eliminarProducto(Long idProducto) {
        Producto productoExistente = productoRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto con ID " + idProducto + " no encontrado"));
        productoRepository.deleteById(idProducto);
    }

    @Override
    public ProductoDTO cambiarEstadoProducto(Long idProducto, EstadoProducto nuevoEstadoProducto) {
        Producto productoExistente = productoRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto con ID " + idProducto + " no encontrado"));
        productoExistente.setEstadoProducto(nuevoEstadoProducto);

        Producto productoActualizado = productoRepository.save(productoExistente);
        return productoMapper.toDto(productoActualizado);
    }

    @Override
    public List<ProductoDTO> obtenerProductosPorEstado(EstadoProducto estadoProducto) {
        List<Producto> productos = productoRepository.findByEstadoProducto(estadoProducto);
        return productos.stream()
                .map(productoMapper::toDto)
                .toList();
    }

    //Obtener todos los productos por categoria
    @Override
    public List<Producto> obtenerProductosPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaIdCategoria(categoriaId);
    }


}
