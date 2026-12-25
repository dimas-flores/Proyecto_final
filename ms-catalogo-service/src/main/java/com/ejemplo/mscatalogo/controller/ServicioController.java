package com.ejemplo.mscatalogo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.ejemplo.mscatalogo.entity.Servicio;
import com.ejemplo.mscatalogo.repository.ServicioRepository;

@RestController
@RequestMapping("/servicio")
public class ServicioController {
    private final ServicioRepository repository;
    public ServicioController(ServicioRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Servicio> listar() { return repository.findAll(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Servicio guardar(@RequestBody Servicio datos) { datos.id = null; return repository.save(datos); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { repository.deleteById(id); }
}
