package com.biblioteca_api.repository;

import com.biblioteca_api.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    // Este método busca donde 'eliminado' sea falso
    List<Libro> findByEliminadoFalse();
}

