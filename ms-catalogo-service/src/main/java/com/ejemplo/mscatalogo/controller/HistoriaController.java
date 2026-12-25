package com.ejemplo.mscatalogo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.ejemplo.mscatalogo.entity.Historia;
import com.ejemplo.mscatalogo.repository.HistoriaRepository;

@RestController
@RequestMapping("/historia")
public class HistoriaController {
    private final HistoriaRepository repository;
    public HistoriaController(HistoriaRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Historia> listar() { return repository.findAll(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Historia guardar(@RequestBody Historia datos) { datos.id = null; return repository.save(datos); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { repository.deleteById(id); }
}
