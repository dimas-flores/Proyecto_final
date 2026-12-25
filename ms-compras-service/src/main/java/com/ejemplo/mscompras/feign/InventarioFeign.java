package com.ejemplo.mscompras.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name = "ms-inventario-service", path = "/inventario/movimientos")
public interface InventarioFeign {
    record Linea(Integer productoId, int cantidad) { }
    record Movimiento(String referencia, String tipo, List<Linea> lineas) { }

    @PostMapping void aplicar(@RequestBody Movimiento movimiento);
    @PostMapping("/{referencia}/anular") void anular(@PathVariable("referencia") String referencia);
}
