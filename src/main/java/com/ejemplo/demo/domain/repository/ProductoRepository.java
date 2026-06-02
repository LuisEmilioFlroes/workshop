package com.ejemplo.demo.domain.repository;

import com.ejemplo.demo.domain.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Page<Producto> findByCategoriaId(Long categoriaId, Pageable pageable);

    boolean existsByNombreIgnoreCaseAndCategoriaId(String nombre, Long categoriaId);
}
