package com.lta.cursoapis.controller;

import com.lta.cursoapis.dto.ProductoDTO;
import com.lta.cursoapis.entity.Producto;
import com.lta.cursoapis.enums.EstadoProducto;
import com.lta.cursoapis.repository.CategoriaRepository;
import com.lta.cursoapis.service.CategoriaService;
import com.lta.cursoapis.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;
    @Autowired
    private CategoriaRepository categoriaRpository;

    //Nuevo endpoint para registrar una lista de productos
    @PostMapping("registrar-lista")
    public ResponseEntity<List<Producto>> registrarProductos(@RequestBody List<Producto> productos) {
        List<Producto> nuevosProductos = productoService.registrarProductos(productos);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevosProductos);
    }

    /*@PostMapping("registrar")
    public ResponseEntity<?> registrarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.registrarProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }*/
    @PostMapping("registrar/{categoriaId}")
    public ResponseEntity<?> registrarProducto(
            @PathVariable Long categoriaId,
            @Valid @ModelAttribute ProductoDTO productoDTO) {

        ProductoDTO productoBBDD =
                productoService.registrarProducto(categoriaId, productoDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(productoBBDD);
    }

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarProductos() {
        List<ProductoDTO> productosDtos = productoService.listarProducto();
        return ResponseEntity.ok(productosDtos);
    }

    @GetMapping("/buscar/nombre/{nombre}")
    public ResponseEntity<?> buscarPorNombre(@PathVariable String nombre){
        Optional<ProductoDTO> productoDTO = productoService.buscarPorNombre(nombre);
        return productoDTO.isPresent() ? ResponseEntity.ok(productoDTO.get())
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado");
    }

    @GetMapping("/buscar/id/{idProducto}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long idProducto){
        Optional<ProductoDTO> productoDTO = productoService.buscarPorId(idProducto);
        return productoDTO.isPresent() ? ResponseEntity.ok(productoDTO.get())
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado");
    }

    /*@PutMapping("/actualizar/{idProducto}")
    public ResponseEntity<?> actualizarProducto(@PathVariable Long idProducto, @RequestBody Producto producto){
        try{
            Producto productoActualizado = new Producto();
            productoActualizado.setIdProducto(idProducto);
            productoActualizado.setNombreProducto(producto.getNombreProducto());
            productoActualizado.setDescripcion(producto.getDescripcion());
            productoActualizado.setPrecio(producto.getPrecio());
            productoActualizado.setCantidad(producto.getCantidad());
            productoActualizado.setEstadoProducto(producto.getEstadoProducto());

            Producto productoBBDD = productoService.actualizarProducto(idProducto, productoActualizado);
            return ResponseEntity.ok(productoActualizado);
        }catch (Exception exception){
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
        }
    }*/
    @PutMapping("/actualizar/{idProducto}")
    public ResponseEntity<?> actualizarProducto(
            @PathVariable Long idProducto,
            @RequestParam("nombreProducto")String nombreProducto,
            @RequestParam("descripcion")String descripcion,
            @RequestParam("precio")Double precio,
            @RequestParam("cantidad")int cantidad,
            @RequestParam("estado")EstadoProducto estado){
        try{
            ProductoDTO productoDTO = new ProductoDTO();
            productoDTO.setNombreProducto(nombreProducto);
            productoDTO.setDescripcion(descripcion);
            productoDTO.setPrecio(precio);
            productoDTO.setCantidad(cantidad);
            productoDTO.setEstado(estado);

            ProductoDTO productoActualizado = productoService.actualizarProducto(idProducto, productoDTO);
            return ResponseEntity.ok(productoActualizado);
        }catch (Exception exception){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
        }
    }

    @DeleteMapping("/{idProducto}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long idProducto){
        try{
            productoService.eliminarProducto(idProducto);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }catch (Exception exception){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
        }
    }

    @PutMapping("/estado/{idProducto}")
    public ResponseEntity<?> cambiarEstadoProducto(@PathVariable Long idProducto, @RequestBody EstadoProducto estadoProducto){
        try{
            ProductoDTO productoActualizado = productoService.cambiarEstadoProducto(idProducto, estadoProducto);
            return ResponseEntity.ok(productoActualizado);
        }catch (Exception exception){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
        }
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ProductoDTO>> listarProductosPorEstado(@PathVariable EstadoProducto estado){
        List<ProductoDTO> productoDTOS = productoService.obtenerProductosPorEstado(estado);
        return ResponseEntity.ok(productoDTOS);
    }

    //Obtener todos los productos por categoria
    @GetMapping("/categoria/{idcategoria}")
    public ResponseEntity<?> obtenerProductosPorCategoria(@PathVariable Long categoriaId){
        //1.Validar si la categoria existe
        boolean categoriaExiste = categoriaRpository.existsById(categoriaId);
        if(!categoriaExiste){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Categoría no existente");
        }
        //2.Obtener Productos
        List<Producto> productos = productoService.obtenerProductosPorCategoria(categoriaId);
        //3.Si no hay productos
        if(productos.isEmpty()){
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body("No hay productos en esta categoria");
        }
        //4.Retornar productos encontrados
        return ResponseEntity.ok(productos);
    }
}
