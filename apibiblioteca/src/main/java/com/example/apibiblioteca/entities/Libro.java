package com.example.apibiblioteca.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table (name = "libros")
@Entity
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Size (min = 3)
    private String titulo;
    @NotBlank
    @Column (unique = true)
    private String isbn;
    @NotNull
    private LocalDate fechaPublicacion;
    @CreationTimestamp
    @Column (updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaCreacion;

    @ManyToMany
    @JoinTable(
            name ="libros_autores",
            joinColumns = @JoinColumn(name = "libro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    private List<Autor> autores = new ArrayList<>();
    //Con orphanRemoval, se borran los ejemplares huérfanos al eliminar un libro.
    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, orphanRemoval = true )
    @JsonManagedReference
    private List<Ejemplar> ejemplares = new ArrayList<>();
}
