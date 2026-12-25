package com.ejemplo.msventas.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.msventas.entity.*;
import com.ejemplo.msventas.repository.VentaRepository;
import com.ejemplo.msventas.service.VentaService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/venta")
public class VentaController {
    private final VentaService service;
    private final VentaRepository repository;
    public VentaController(VentaService service, VentaRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping
    public List<Venta> listar() { return repository.findAll(Sort.by("id").descending()); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Venta registrar(@Valid @RequestBody VentaService.Solicitud solicitud) { return service.registrar(solicitud); }
}
