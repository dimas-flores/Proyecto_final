package com.ejemplo.mscompras.service;

import com.ejemplo.mscompras.entity.*;
import com.ejemplo.mscompras.repository.CompraRepository;
import com.ejemplo.mscompras.feign.*;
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
public class CompraService {
    public record Item(@NotNull Integer productoId, @Positive int cantidad, @NotNull @Positive BigDecimal precio) { }
    public record Solicitud(@NotNull Integer proveedorId, @NotEmpty List<@Valid Item> items) { }

    private final CompraRepository repository;
    private final CatalogoFeign catalogo;
    private final InventarioFeign inventario;
    private final CajaFeign caja;
    private final ProductoFeign productos;
    private static final Logger log = LoggerFactory.getLogger(CompraService.class);

    public CompraService(CompraRepository repository, CatalogoFeign catalogo, InventarioFeign inventario, CajaFeign caja, ProductoFeign productos) {
        this.repository = repository;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.caja = caja;
        this.productos = productos;
    }

    public Compra registrar(Solicitud solicitud) {
        var tx = preparar(solicitud);          // 1. validar en catálogo
        tx = repository.save(tx);              // 2. guardar como PENDIENTE
        var lineas = tx.detalles.stream().map(d -> new InventarioFeign.Linea(d.productoId, d.cantidad)).toList();
        try {
            caja.aplicar(new CajaFeign.Movimiento(tx.referencia, "EGRESO", tx.total, "Compra a proveedor " + tx.proveedor));
            inventario.aplicar(new InventarioFeign.Movimiento(tx.referencia, "ENTRADA", lineas));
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

    private Compra preparar(Solicitud solicitud) {
        var tx = new Compra();
        tx.referencia = "COMPRA-" + UUID.randomUUID();
        tx.proveedorId = solicitud.proveedorId();
        tx.total = BigDecimal.ZERO;
        try {
            tx.proveedor = catalogo.proveedor(solicitud.proveedorId()).nombre();
            for (var item : solicitud.items()) {
                var p = productos.producto(item.productoId());
                var d = new Detalle();
                d.productoId = p.id();
                d.producto = p.nombre();
                d.cantidad = item.cantidad();
                d.precio = item.precio();
                tx.detalles.add(d);
                tx.total = tx.total.add(d.precio.multiply(BigDecimal.valueOf(d.cantidad)));
            }
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proveedor o el producto no existe en catálogo");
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
