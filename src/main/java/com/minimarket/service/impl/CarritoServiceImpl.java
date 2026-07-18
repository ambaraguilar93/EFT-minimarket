package com.minimarket.service.impl;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.CarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarritoServiceImpl implements CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Carrito> findAll() {
        return carritoRepository.findAll();
    }

    @Override
    public Carrito findById(Long id) {
        return carritoRepository.findById(id).orElse(null);
    }

    @Override
    public Carrito save(Carrito carrito) {
        Usuario usuarioGestionado = null;
        if (carrito.getUsuario() != null && carrito.getUsuario().getId() != null) {
            usuarioGestionado = usuarioRepository.findById(carrito.getUsuario().getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Usuario no encontrado con id: " + carrito.getUsuario().getId()));
        }
        Producto productoGestionado = null;
        if (carrito.getProducto() != null && carrito.getProducto().getId() != null) {
            productoGestionado = productoRepository.findById(carrito.getProducto().getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado con id: " + carrito.getProducto().getId()));
        }

        if (carrito.getId() != null) {

            Carrito carritoGestionado = carritoRepository.findById(carrito.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Carrito no encontrado con id: " + carrito.getId()));
            carritoGestionado.setCantidad(carrito.getCantidad());
            if (usuarioGestionado != null) {
                carritoGestionado.setUsuario(usuarioGestionado);
            }
            if (productoGestionado != null) {
                carritoGestionado.setProducto(productoGestionado);
            }
            return carritoRepository.save(carritoGestionado);
        }

        if (usuarioGestionado != null) {
            carrito.setUsuario(usuarioGestionado);
        }
        if (productoGestionado != null) {
            carrito.setProducto(productoGestionado);
        }
        return carritoRepository.save(carrito);
    }

    @Override
    public void deleteById(Long id) {
        carritoRepository.deleteById(id);
    }

    @Override
    public List<Carrito> findByUsuarioId(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId);
    }
}