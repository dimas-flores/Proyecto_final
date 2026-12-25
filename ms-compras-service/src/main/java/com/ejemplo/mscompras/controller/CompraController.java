package com.ejemplo.mscompras.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.mscompras.entity.*;
import com.ejemplo.mscompras.repository.CompraRepository;
import com.ejemplo.mscompras.service.CompraService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/compra")
public class CompraController {
    private final CompraService service;
    private final CompraRepository repository;
    public CompraController(CompraService service, CompraRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping
    public List<Compra> listar() { return repository.findAll(Sort.by("id").descending()); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Compra registrar(@Valid @RequestBody CompraService.Solicitud solicitud) { return service.registrar(solicitud); }
}
