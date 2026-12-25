package com.ejemplo.mscatalogo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import jakarta.validation.Valid;
import com.ejemplo.mscatalogo.entity.Cliente;
import com.ejemplo.mscatalogo.repository.ClienteRepository;

@RestController
@RequestMapping("/cliente")
public class ClienteController {
    private final ClienteRepository repository;
    public ClienteController(ClienteRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Cliente> listar() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Cliente guardar(@Valid @RequestBody Cliente datos) {
        datos.id = null;
        return repository.save(datos);
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Integer id, @Valid @RequestBody Cliente datos) {
        buscar(id);
        datos.id = id;
        return repository.save(datos);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { repository.delete(buscar(id)); }
}
