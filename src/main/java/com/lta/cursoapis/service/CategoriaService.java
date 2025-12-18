package com.lta.cursoapis.service;

import com.lta.cursoapis.dto.CategoriaDTO;
import com.lta.cursoapis.entity.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaService {
    CategoriaDTO crearCategoria(CategoriaDTO categoriaDTO);

    List<CategoriaDTO> listarCategoria();

    Optional<CategoriaDTO> obtenerCategoriaPorId(Long idCategoria);

    CategoriaDTO actualizarCategoria(Long idCategoria, CategoriaDTO categoriaDTO);

    void eliminarCategoria(Long idCategoria);
}
