package com.example.apibiblioteca.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record PerfilDTO(
        String nombre,
        String apellidos,
        String email,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate fechaRegistro
) {}