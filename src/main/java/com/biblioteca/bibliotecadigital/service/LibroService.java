package com.biblioteca.bibliotecadigital.service;

import com.biblioteca.bibliotecadigital.entity.Libro;
import com.biblioteca.bibliotecadigital.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository){
        this.libroRepository = libroRepository;
    }


    public List<Libro> obtenerTodosLosLibros() {
        return libroRepository.findAll();
    }

    public Optional<Libro> obtenerLibroPorId(Long id) {
        return libroRepository.findById(id);
    }

    public Libro crearLibro(Libro libro) {
        // Verificar que no exista el ISBN
        if (libroRepository.findByIsbn(libro.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un libro con el ISBN: " + libro.getIsbn());
        }

        // Establecer fecha de registro
        libro.setFechaRegistro(LocalDate.now());
        libro.setDisponible(true);

        // Guardar en la base de datos
        return libroRepository.save(libro);
    }

    public Libro actualizarLibro(Long id, Libro libroActualizado) {
        return libroRepository.findById(id)
                .map(libro -> {
                    libro.setTitulo(libroActualizado.getTitulo());
                    libro.setAutor(libroActualizado.getAutor());
                    libro.setAnioPublicacion(libroActualizado.getAnioPublicacion());
                    libro.setDescripcion(libroActualizado.getDescripcion());
                    return libroRepository.save(libro);
                })
                .orElseThrow(() -> new RuntimeException("Libro no encontrado con ID: " + id));
    }

    public void eliminarLibro(Long id) {
        if (!libroRepository.existsById(id)) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        libroRepository.deleteById(id);
    }

    public List<Libro> buscarPorTitulo(String titulo) {
        return libroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public List<Libro> obtenerLibrosDisponibles() {
        return libroRepository.findByDisponibleTrue();
    }

}
