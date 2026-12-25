package com.ejemplo.mscaja.service;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ejemplo.mscaja.entity.*;
import com.ejemplo.mscaja.repository.*;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CajaService {
    private final CajaRepository caja;
    private final MovimientoCajaRepository movimientos;
    public CajaService(CajaRepository caja, MovimientoCajaRepository movimientos) {
        this.caja = caja;
        this.movimientos = movimientos;
    }

    @Bean
    ApplicationRunner crearCaja() {
        return args -> { if (!caja.existsById(1)) caja.save(new Caja()); };
    }

    @Transactional
    public void aplicar(String referencia, String tipo, BigDecimal monto, String concepto) {
        var previo = movimientos.findById(referencia);
        if (previo.isPresent()) {
            if (previo.get().anulado) throw new ResponseStatusException(HttpStatus.CONFLICT, "La operación fue anulada");
            return;
        }
        var m = new MovimientoCaja();
        m.referencia = referencia;
        m.tipo = tipo;
        m.monto = monto;
        m.concepto = concepto;
        movimientos.saveAndFlush(m);
        mover(tipo.equals("INGRESO") ? monto : monto.negate());
    }

    @Transactional
    public void anular(String referencia) {
        var m = movimientos.findById(referencia).orElse(null);
        if (m == null) {
            m = new MovimientoCaja();
            m.referencia = referencia;
        } else if (!m.anulado) {
            mover(m.tipo.equals("INGRESO") ? m.monto.negate() : m.monto);
        }
        m.anulado = true;
        movimientos.save(m);
    }

    private void mover(BigDecimal delta) {
        if (caja.ajustar(delta) == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Saldo insuficiente en caja");
    }
}
