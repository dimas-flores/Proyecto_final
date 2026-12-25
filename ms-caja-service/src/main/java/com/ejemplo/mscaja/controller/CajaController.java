package com.ejemplo.mscaja.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.mscaja.entity.*;
import com.ejemplo.mscaja.repository.*;
import com.ejemplo.mscaja.service.CajaService;
import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/caja")
public class CajaController {
    public record Movimiento(@NotBlank String referencia, @NotNull @Pattern(regexp = "INGRESO|EGRESO") String tipo,
                             @NotNull @Positive BigDecimal monto, String concepto) { }
    public record Estado(BigDecimal saldo, List<MovimientoCaja> movimientos) { }

    private final CajaService service;
    private final CajaRepository caja;
    private final MovimientoCajaRepository movimientos;
    public CajaController(CajaService service, CajaRepository caja, MovimientoCajaRepository movimientos) {
        this.service = service;
        this.caja = caja;
        this.movimientos = movimientos;
    }

    @GetMapping
    public Estado estado() {
        var lista = movimientos.findAll(Sort.by("fecha").descending()).stream().filter(m -> m.tipo != null).toList();
        return new Estado(caja.findById(1).map(c -> c.saldo).orElse(BigDecimal.ZERO), lista);
    }

    @PostMapping("/movimientos")
    public void aplicar(@Valid @RequestBody Movimiento m) { service.aplicar(m.referencia(), m.tipo(), m.monto(), m.concepto()); }

    @PostMapping("/movimientos/{referencia}/anular")
    public void anular(@PathVariable String referencia) { service.anular(referencia); }
}
