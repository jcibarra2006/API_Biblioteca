package com.biblioteca_api.service;

import com.biblioteca_api.dto.LibroDTO;
import com.biblioteca_api.model.Libro;
import com.biblioteca_api.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    // Convertir de Entidad a DTO (Manual)
    private LibroDTO convertirADTO(Libro libro) {
        LibroDTO dto = new LibroDTO();
        dto.setId(libro.getId());
        dto.setTitulo(libro.getTitulo());
        dto.setAutor(libro.getAutor());
        dto.setIsbn(libro.getIsbn());
        dto.setAnioPublicacion(libro.getAnioPublicacion());
        dto.setEditorial(libro.getEditorial());
        return dto;
    }

    // Convertir de DTO a Entidad (Manual)
    private Libro convertirAEntidad(LibroDTO dto) {
        Libro libro = new Libro();
        // No seteamos ID porque es nuevo
        libro.setTitulo(dto.getTitulo());
        libro.setAutor(dto.getAutor());
        libro.setIsbn(dto.getIsbn());
        libro.setAnioPublicacion(dto.getAnioPublicacion());
        libro.setEditorial(dto.getEditorial());
        return libro;
    }

    // --- MÉTODOS PÚBLICOS ---

    // 1. Obtener solo los NO eliminados
    public List<LibroDTO> obtenerTodos() {
        // Usamos el nuevo método del repositorio findByEliminadoFalse()
        return libroRepository.findByEliminadoFalse()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public Optional<LibroDTO> obtenerPorId(Long id) {
        return libroRepository.findById(id).map(this::convertirADTO);
    }

    public LibroDTO guardar(LibroDTO libroDTO) {
        Libro libro = convertirAEntidad(libroDTO);
        // Por defecto 'eliminado' ya es false en la clase Libro
        return convertirADTO(libroRepository.save(libro));
    }

    public Optional<LibroDTO> actualizar(Long id, LibroDTO libroDTO) {
        return libroRepository.findById(id).map(libroExistente -> {
            libroExistente.setTitulo(libroDTO.getTitulo());
            libroExistente.setAutor(libroDTO.getAutor());
            libroExistente.setIsbn(libroDTO.getIsbn());
            libroExistente.setAnioPublicacion(libroDTO.getAnioPublicacion());
            libroExistente.setEditorial(libroDTO.getEditorial());
            return convertirADTO(libroRepository.save(libroExistente));
        });
    }

    // 2. BORRADO LÓGICO (Soft Delete)
    public boolean eliminar(Long id) {
        return libroRepository.findById(id).map(libro -> {
            // En lugar de borrar, marcamos como eliminado
            libro.setEliminado(true);
            libroRepository.save(libro); // Guardamos el cambio
            return true;
        }).orElse(false);
    }
}
