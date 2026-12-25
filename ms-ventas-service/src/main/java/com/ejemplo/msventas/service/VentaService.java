package com.ejemplo.msventas.service;

import com.ejemplo.msventas.entity.*;
import com.ejemplo.msventas.repository.VentaRepository;
import com.ejemplo.msventas.feign.*;
import feign.FeignException;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;
import org.slf4j.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Transacción distribuida (patrón saga): cada microservicio tiene su base de datos,
 * así que si un paso falla se anulan los anteriores.
 */
@Service
public class VentaService {
    public record Item(@NotNull Integer productoId, @Positive int cantidad) { }
    public record Solicitud(@NotNull Integer clienteId, @NotEmpty List<@Valid Item> items) { }

    private final VentaRepository repository;
    private final CatalogoFeign catalogo;
    private final InventarioFeign inventario;
    private final CajaFeign caja;
    private final ProductoFeign productos;
    private static final Logger log = LoggerFactory.getLogger(VentaService.class);

    public VentaService(VentaRepository repository, CatalogoFeign catalogo, InventarioFeign inventario, CajaFeign caja, ProductoFeign productos) {
        this.repository = repository;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.caja = caja;
        this.productos = productos;
    }

    public Venta registrar(Solicitud solicitud) {
        var tx = preparar(solicitud);          // 1. validar en catálogo
        tx = repository.save(tx);              // 2. guardar como PENDIENTE
        var lineas = tx.detalles.stream().map(d -> new InventarioFeign.Linea(d.productoId, d.cantidad)).toList();
        try {
            inventario.aplicar(new InventarioFeign.Movimiento(tx.referencia, "SALIDA", lineas));
            caja.aplicar(new CajaFeign.Movimiento(tx.referencia, "INGRESO", tx.total, "Venta a cliente " + tx.cliente));
        } catch (RuntimeException e) {
            String ref = tx.referencia;
            boolean inventarioOk = intentar(() -> inventario.anular(ref));
            boolean cajaOk = intentar(() -> caja.anular(ref));
            tx.estado = inventarioOk && cajaOk ? "ANULADA" : "REVISAR";
            repository.save(tx);
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensaje(e));
        }
        tx.estado = "CONFIRMADA";
        return repository.save(tx);
    }

    private Venta preparar(Solicitud solicitud) {
        var tx = new Venta();
        tx.referencia = "VENTA-" + UUID.randomUUID();
        tx.clienteId = solicitud.clienteId();
        tx.total = BigDecimal.ZERO;
        try {
            tx.cliente = catalogo.cliente(solicitud.clienteId()).nombre();
            for (var item : solicitud.items()) {
                var p = productos.producto(item.productoId());
                var d = new Detalle();
                d.productoId = p.id();
                d.producto = p.nombre();
                d.cantidad = item.cantidad();
                d.precio = p.precio();
                tx.detalles.add(d);
                tx.total = tx.total.add(d.precio.multiply(BigDecimal.valueOf(d.cantidad)));
            }
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente o el producto no existe en catálogo");
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catálogo no disponible");
        }
        return tx;
    }

    private boolean intentar(Runnable accion) {
        try { accion.run(); return true; } catch (RuntimeException e) { log.error("No se pudo compensar", e); return false; }
    }

    /** Recupera el "mensaje" que devolvió el otro microservicio. */
    private String mensaje(RuntimeException e) {
        if (e instanceof FeignException f) {
            var m = Pattern.compile("\"mensaje\":\"([^\"]*)\"").matcher(f.contentUTF8());
            if (m.find()) return m.group(1);
        }
        return "No se pudo completar: un microservicio no está disponible";
    }
}
