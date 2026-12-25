package com.ejemplo.mscatalogo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import jakarta.validation.Valid;
import com.ejemplo.mscatalogo.entity.Proveedor;
import com.ejemplo.mscatalogo.repository.ProveedorRepository;

@RestController
@RequestMapping("/proveedor")
public class ProveedorController {
    private final ProveedorRepository repository;
    public ProveedorController(ProveedorRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Proveedor> listar() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Proveedor buscar(@PathVariable Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Proveedor guardar(@Valid @RequestBody Proveedor datos) {
        datos.id = null;
        return repository.save(datos);
    }

    @PutMapping("/{id}")
    public Proveedor actualizar(@PathVariable Integer id, @Valid @RequestBody Proveedor datos) {
        buscar(id);
        datos.id = id;
        return repository.save(datos);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { repository.delete(buscar(id)); }
}
