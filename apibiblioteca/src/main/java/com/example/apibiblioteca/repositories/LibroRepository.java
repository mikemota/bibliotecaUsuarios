package com.example.apibiblioteca.repositories;

import com.example.apibiblioteca.dto.LibroYNumEjemplaresDTO;
import com.example.apibiblioteca.entities.Libro;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Obtengo los libros a partir de una cadena de texto.
    List<Libro> findByTituloContainingIgnoreCase(String texto, Pageable pageable);

    // Obtengo lista de libros por fecha de publicación
    List<Libro> findByFechaPublicacion(LocalDate fecha);

    // Obtengo el número de publicaciones por fecha
    long countByFechaPublicacionBefore(LocalDate fecha);

    // Utilizo between porque hay hora y tengo que elegir todas las hora del dia.
    List<Libro>findByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);

    // Consulta para el DTO
    @Query("SELECT new com.example.apibiblioteca.dto.LibroYNumEjemplaresDTO(l.id, l.titulo, l.isbn, l.fechaPublicacion, COUNT(e)) " +
            "FROM Libro l LEFT JOIN l.ejemplares e " +
            "GROUP BY l.id, l.titulo, l.isbn, l.fechaPublicacion")
    List<LibroYNumEjemplaresDTO> findLibroYNumEjemplares();

    // Consultar el numero de libros antes de un año introducido.
    @Query("SELECT COUNT(l) FROM Libro l WHERE YEAR(l.fechaPublicacion) < :anio")
    long countLibrosAntesDeAnio(@Param("anio") int anio);

}