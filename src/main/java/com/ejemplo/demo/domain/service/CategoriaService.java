package com.ejemplo.demo.domain.service;

import com.ejemplo.demo.api.dto.CategoriaRequest;
import com.ejemplo.demo.api.dto.CategoriaResponse;
import com.ejemplo.demo.api.exception.RecursoNoEncontradoException;
import com.ejemplo.demo.domain.model.Categoria;
import com.ejemplo.demo.domain.repository.CategoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public Page<CategoriaResponse> listar(Pageable pageable) {
        return categoriaRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtenerPorId(Long id) {
        return toResponse(buscarOFallar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        validarNombreUnico(request.nombre(), null);
        Categoria categoria = new Categoria(request.nombre().trim(), request.descripcion());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarOFallar(id);
        validarNombreUnico(request.nombre(), id);
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(request.descripcion());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoria con id " + id + " no encontrada");
        }
        categoriaRepository.deleteById(id);
    }

    // Metodo de acceso para uso en otros servicios
    public Categoria buscarOFallar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Categoria con id " + id + " no encontrada"));
    }

    private void validarNombreUnico(String nombre, Long idExcluido) {
        categoriaRepository.findByNombreIgnoreCase(nombre.trim()).ifPresent(existente -> {
            if (!existente.getId().equals(idExcluido)) {
                throw new IllegalArgumentException(
                        "Ya existe una categoria con el nombre '" + nombre + "'");
            }
        });
    }

    private CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(
                c.getId(),
                c.getNombre(),
                c.getDescripcion(),
                c.getCreadoEn(),
                c.getActualizadoEn()
        );
    }
}
