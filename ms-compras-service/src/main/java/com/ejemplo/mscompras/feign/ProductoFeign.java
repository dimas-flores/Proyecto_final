package com.ejemplo.mscompras.feign;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-producto-service")
public interface ProductoFeign {
    record Producto(Integer id, String nombre, BigDecimal precio) { }

    @GetMapping("/producto/{id}") Producto producto(@PathVariable("id") Integer id);
}
