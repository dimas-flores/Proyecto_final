package com.ejemplo.msinventario.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.msinventario.entity.*;
import com.ejemplo.msinventario.repository.StockRepository;
import com.ejemplo.msinventario.service.InventarioService;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@RestController
@RequestMapping("/inventario")
public class InventarioController {
    public record Movimiento(@NotBlank String referencia, @Pattern(regexp = "ENTRADA|SALIDA") @NotNull String tipo,
                             @NotEmpty List<@Valid Linea> lineas) { }

    private final InventarioService service;
    private final StockRepository stocks;
    public InventarioController(InventarioService service, StockRepository stocks) {
        this.service = service;
        this.stocks = stocks;
    }

    @GetMapping
    public List<Stock> listar() { return stocks.findAll(); }

    @PostMapping("/movimientos")
    public void aplicar(@Valid @RequestBody Movimiento m) { service.aplicar(m.referencia(), m.tipo(), m.lineas()); }

    @PostMapping("/movimientos/{referencia}/anular")
    public void anular(@PathVariable String referencia) { service.anular(referencia); }
}
