package com.ejemplo.msventas.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@FeignClient(name = "ms-catalogo-service")
public interface CatalogoFeign {
    record Persona(Integer id, String nombre, String documento) { }
    record NuevoCliente(String nombre, String documento, String telefono) { }

    @GetMapping("/cliente") java.util.List<Persona> clientes();
    @PostMapping("/cliente") Persona crearCliente(@RequestBody NuevoCliente cliente);
    @GetMapping("/cliente/{id}") Persona cliente(@PathVariable("id") Integer id);
}
