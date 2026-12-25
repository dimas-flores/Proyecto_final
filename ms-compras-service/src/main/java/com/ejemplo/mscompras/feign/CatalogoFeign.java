package com.ejemplo.mscompras.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@FeignClient(name = "ms-catalogo-service")
public interface CatalogoFeign {
    record Persona(Integer id, String nombre) { }

    @GetMapping("/proveedor/{id}") Persona proveedor(@PathVariable("id") Integer id);
}
