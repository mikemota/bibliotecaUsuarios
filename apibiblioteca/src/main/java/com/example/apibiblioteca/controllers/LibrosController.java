package com.example.apibiblioteca.controllers;

import com.example.apibiblioteca.dto.LibroYNumEjemplaresDTO;
import com.example.apibiblioteca.entities.Autor;
import com.example.apibiblioteca.entities.Ejemplar;
import com.example.apibiblioteca.entities.Libro;
import com.example.apibiblioteca.repositories.AutorRepository;
import com.example.apibiblioteca.repositories.EjemplarRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.apibiblioteca.repositories.LibroRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/libros")
public class LibrosController {

    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private AutorRepository autorRepository;
    @Autowired
    private EjemplarRepository ejemplarRepository;

    @GetMapping
    public ResponseEntity<?> findAllLibros(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String fecha,
            @PageableDefault(page = 0, size = 10, sort = "titulo", direction = Sort.Direction.ASC) Pageable pageable) {


        // Filtro por título
        if (titulo != null && !titulo.isBlank()) {
            List<Libro> libros = libroRepository.findByTituloContainingIgnoreCase(titulo, pageable);
            if (libros.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(libros);
        }

        // Filtro por fecha de creación
        if (fecha != null && !fecha.isBlank()) {
            try {
                LocalDate fechaLocalDate = LocalDate.parse(fecha);
                LocalDateTime inicio = fechaLocalDate.atStartOfDay();
                LocalDateTime fin = fechaLocalDate.atTime(23, 59, 59);

                List<Libro> libros = libroRepository.findByFechaCreacionBetween(inicio, fin);
                if (libros.isEmpty()) {
                    return ResponseEntity.noContent().build();
                }
                return ResponseEntity.ok(libros);
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest().body("Formato de fecha inválido. Use YYYY-MM-DD");
            }
        }


        Page<Libro> libros = libroRepository.findAll(pageable);
        return ResponseEntity.ok(libros);
    }

    @GetMapping("/resumen")
    public ResponseEntity<List<LibroYNumEjemplaresDTO>> listarLibrosResumen() {
        List<LibroYNumEjemplaresDTO> resumen = libroRepository.findLibroYNumEjemplares();
        return ResponseEntity.ok(resumen);
    }

    @PostMapping
    public ResponseEntity<?> createLibro(@Valid @RequestBody Libro libro) {
        try {
            Libro libroGuardado = libroRepository.save(libro);
            return ResponseEntity.status(201).body(libroGuardado);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body("ISBN repetido.");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> findLibro(@PathVariable Long id) {
        return libroRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteLibro(@PathVariable Long id) {
        return libroRepository.findById(id)
                .map(libro -> {

                    libro.getEjemplares().forEach(e -> e.setLibro(null));
                    libro.getEjemplares().clear();
                    libroRepository.save(libro);


                    libroRepository.delete(libro);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{libroId}/autor/{autorId}")
    public ResponseEntity<?> addAutorbyLibro(@PathVariable Long libroId, @PathVariable Long autorId) {
        Optional<Autor> autorOpt = autorRepository.findById(autorId);
        Optional<Libro> libroOpt = libroRepository.findById(libroId);

        if (autorOpt.isPresent() && libroOpt.isPresent()) {
            Autor autor = autorOpt.get();
            Libro libro = libroOpt.get();

            if (!libro.getAutores().contains(autor)) {
                libro.getAutores().add(autor);
            }

            libroRepository.save(libro);

            return ResponseEntity.ok(libro);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{libroId}/autor/{autorId}")
    public ResponseEntity<?> removeAutorFromLibro(@PathVariable Long libroId, @PathVariable Long autorId) {
        Optional<Autor> autorOpt = autorRepository.findById(autorId);
        Optional<Libro> libroOpt = libroRepository.findById(libroId);

        if (autorOpt.isPresent() && libroOpt.isPresent()) {
            Autor autor = autorOpt.get();
            Libro libro = libroOpt.get();

            if (libro.getAutores().contains(autor)) {
                libro.getAutores().remove(autor);

                libroRepository.save(libro);

                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/ejemplares")
    public ResponseEntity<?> addEjemplarToLibro(@PathVariable Long id, @RequestBody Ejemplar ejemplar) {
        return libroRepository.findById(id)
                .map(libro -> {
                    if (ejemplar.getDisponible() == null) {
                        ejemplar.setDisponible(true);
                    }

                    ejemplar.setLibro(libro);
                    libro.getEjemplares().add(ejemplar);

                    try {
                        Libro libroGuardado = libroRepository.save(libro);
                        return ResponseEntity.status(201).body(libroGuardado);
                    } catch (Exception e) {
                        return ResponseEntity.badRequest()
                                .body("Error al crear ejemplar: " + e.getMessage());
                    }
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{libroId}/ejemplares/{ejemplarId}")
    public ResponseEntity<Libro> deleteEjemplarFromLibro(@PathVariable Long libroId, @PathVariable Long ejemplarId){
        Optional<Libro> libroOpt = libroRepository.findById(libroId);
        Optional<Ejemplar> ejemplarOpt = ejemplarRepository.findById(ejemplarId);

        if(libroOpt.isPresent() && ejemplarOpt.isPresent()){
            Libro libro = libroOpt.get();
            Ejemplar ejemplar = ejemplarOpt.get();

            if (libro.getEjemplares().contains(ejemplar)){
                libro.getEjemplares().remove(ejemplar);

                libroRepository.save(libro);
                return ResponseEntity.ok(libro);
            }
        }

        return ResponseEntity.notFound().build();
    }

}