package com.example.apibiblioteca.controllers;

import com.example.apibiblioteca.entities.Autor;
import com.example.apibiblioteca.repositories.AutorRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/autores")

public class AutoresController {

    @Autowired
    private AutorRepository autorRepository;

    @PostMapping
    public ResponseEntity<Autor> createAutor(@Valid @RequestBody Autor autor) {
        Autor nuevoAutor = autorRepository.save(autor);
        return ResponseEntity.status(201).body(nuevoAutor);
    }

}
