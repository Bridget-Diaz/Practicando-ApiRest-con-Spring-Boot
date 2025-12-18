package com.lta.cursoapis.mapper;

import com.lta.cursoapis.dto.ProductoDTO;
import com.lta.cursoapis.entity.Producto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
//mapper convierte el dto a un objeto
public class ProductoMapper {
    @Autowired
    private ModelMapper modelMapper;

    public Producto toEntity(ProductoDTO productoDTO) {
        return modelMapper.map(productoDTO, Producto.class);
    }
    public void toEntity(ProductoDTO productoDTO, Producto productoExistente) {
        modelMapper.map(productoDTO, productoExistente);
    }
    public ProductoDTO toDto(Producto producto) {
        return modelMapper.map(producto, ProductoDTO.class);
    }
}
