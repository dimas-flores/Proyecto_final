package com.ejemplo.msinventario.service;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.msinventario.entity.*;
import com.ejemplo.msinventario.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventarioService {
    private final StockRepository stocks;
    private final OperacionRepository operaciones;
    public InventarioService(StockRepository stocks, OperacionRepository operaciones) {
        this.stocks = stocks;
        this.operaciones = operaciones;
    }

    @Transactional
    public void aplicar(String referencia, String tipo, List<Linea> lineas) {
        var previa = operaciones.findById(referencia);
        if (previa.isPresent()) {
            if (previa.get().anulada) throw new ResponseStatusException(HttpStatus.CONFLICT, "La operación fue anulada");
            return;
        }
        var op = new Operacion();
        op.referencia = referencia;
        op.tipo = tipo;
        op.lineas.addAll(lineas);
        operaciones.saveAndFlush(op);
        mover(lineas, tipo.equals("ENTRADA") ? 1 : -1);
    }

    @Transactional
    public void anular(String referencia) {
        var op = operaciones.findById(referencia).orElse(null);
        if (op == null) {
            // Marca la referencia para que una petición atrasada ya no se aplique.
            op = new Operacion();
            op.referencia = referencia;
        } else if (!op.anulada) {
            mover(op.lineas, op.tipo.equals("ENTRADA") ? -1 : 1);
        }
        op.anulada = true;
        operaciones.save(op);
    }

    private void mover(List<Linea> lineas, int signo) {
        for (var linea : lineas) {
            if (signo > 0 && !stocks.existsById(linea.productoId())) {
                var nuevo = new Stock();
                nuevo.productoId = linea.productoId();
                stocks.saveAndFlush(nuevo);
            }
            if (stocks.ajustar(linea.productoId(), signo * linea.cantidad()) == 0)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente del producto " + linea.productoId());
        }
    }
}
