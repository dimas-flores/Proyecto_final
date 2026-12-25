package com.ejemplo.mscompras.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@FeignClient(name = "ms-caja-service", path = "/caja/movimientos")
public interface CajaFeign {
    record Movimiento(String referencia, String tipo, BigDecimal monto, String concepto) { }

    @PostMapping void aplicar(@RequestBody Movimiento movimiento);
    @PostMapping("/{referencia}/anular") void anular(@PathVariable("referencia") String referencia);
}
