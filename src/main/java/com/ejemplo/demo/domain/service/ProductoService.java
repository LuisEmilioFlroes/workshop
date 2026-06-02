package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.ProductoRequest;
import com.ejemplo.demo.api.dto.ProductoResponse;
import com.ejemplo.demo.api.exception.RecursoNoEncontradoException;
import com.ejemplo.demo.domain.model.Categoria;
import com.ejemplo.demo.domain.model.Producto;
import com.ejemplo.demo.domain.repository.ProductoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public Page<ProductoResponse> listar(Pageable pageable) {
        return productoRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return toResponse(buscarOFallar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Categoria categoria = categoriaService.buscarOFallar(request.categoriaId());
        validarNombreUnicoEnCategoria(request.nombre(), request.categoriaId(), null);
        Producto producto = new Producto(
                request.nombre().trim(),
                request.descripcion(),
                request.precio(),
                categoria
        );
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarOFallar(id);
        Categoria categoria = categoriaService.buscarOFallar(request.categoriaId());
        validarNombreUnicoEnCategoria(request.nombre(), request.categoriaId(), id);
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setCategoria(categoria);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto con id " + id + " no encontrado");
        }
        productoRepository.deleteById(id);
    }

    private Producto buscarOFallar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto con id " + id + " no encontrado"));
    }

    private void validarNombreUnicoEnCategoria(String nombre, Long categoriaId, Long idExcluido) {
        if (productoRepository.existsByNombreIgnoreCaseAndCategoriaId(nombre.trim(), categoriaId)) {
            // Si existe pero es el mismo que estamos actualizando, no es duplicado
            Producto existente = productoRepository.findAll().stream()
                    .filter(p -> p.getNombre().equalsIgnoreCase(nombre.trim())
                            && p.getCategoria().getId().equals(categoriaId))
                    .findFirst()
                    .orElse(null);
            if (existente != null && !existente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException(
                        "Ya existe un producto con el nombre '" + nombre +
                        "' en esa categoria");
            }
        }
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getCreadoEn(),
                p.getActualizadoEn()
        );
    }
}
