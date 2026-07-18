package com.minimarket.service.impl;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Producto findById(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    @Override
    public Producto save(Producto producto) {

        Categoria categoriaGestionada = null;
        if (producto.getCategoria() != null && producto.getCategoria().getId() != null) {
            categoriaGestionada = categoriaRepository.findById(producto.getCategoria().getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Categoría no encontrada con id: " + producto.getCategoria().getId()));
        }

        if (producto.getId() != null) {
            Producto productoGestionado = productoRepository.findById(producto.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado con id: " + producto.getId()));
            productoGestionado.setNombre(producto.getNombre());
            productoGestionado.setPrecio(producto.getPrecio());
            productoGestionado.setStock(producto.getStock());
            if (categoriaGestionada != null) {
                productoGestionado.setCategoria(categoriaGestionada);
            }
            return productoRepository.save(productoGestionado);
        }

        if (categoriaGestionada != null) {
            producto.setCategoria(categoriaGestionada);
        }
        return productoRepository.save(producto);
    }

    @Override
    public void deleteById(Long id) {
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> findByCategoriaId(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }
}