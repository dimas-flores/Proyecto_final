package com.ejemplo.msventas.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.ejemplo.msventas.entity.*;
import com.ejemplo.msventas.feign.*;
import com.ejemplo.msventas.repository.PedidoRepository;
import com.ejemplo.msventas.service.VentaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.data.domain.Sort;

/** Pedidos de la tienda web. El administrador los convierte en venta (descuenta stock y suma a caja). */
@RestController
@RequestMapping("/pedido")
public class PedidoController {
    public record Item(@NotNull Integer productoId, @Positive int cantidad) { }
    public record Solicitud(@NotNull @Pattern(regexp = "\\d{8}|\\d{11}", message = "DNI de 8 o RUC de 11 dígitos") String documento,
                            @NotBlank String telefono, @NotEmpty List<@Valid Item> items) { }

    private final PedidoRepository pedidos;
    private final ProductoFeign productos;
    private final CatalogoFeign catalogo;
    private final VentaService ventas;

    public PedidoController(PedidoRepository pedidos, ProductoFeign productos, CatalogoFeign catalogo, VentaService ventas) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.catalogo = catalogo;
        this.ventas = ventas;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@RequestHeader("X-Usuario") String correo, @RequestHeader("X-Nombre") String nombre,
                        @Valid @RequestBody Solicitud solicitud) {
        var pedido = new Pedido();
        pedido.correo = correo;
        pedido.nombre = URLDecoder.decode(nombre, StandardCharsets.UTF_8);
        pedido.documento = solicitud.documento();
        pedido.telefono = solicitud.telefono();
        for (var item : solicitud.items()) {
            var p = productos.producto(item.productoId()); // el precio lo pone el servidor
            var d = new Detalle();
            d.productoId = p.id();
            d.producto = p.nombre();
            d.cantidad = item.cantidad();
            d.precio = p.precio();
            pedido.detalles.add(d);
            pedido.total = pedido.total.add(p.precio().multiply(BigDecimal.valueOf(item.cantidad())));
        }
        return pedidos.save(pedido);
    }

    @GetMapping("/mios")
    public List<Pedido> mios(@RequestHeader("X-Usuario") String correo) { return pedidos.findByCorreoOrderByIdDesc(correo); }

    @GetMapping
    public List<Pedido> todos() { return pedidos.findAll(Sort.by("id").descending()); }

    @PostMapping("/{id}/atender")
    public Pedido atender(@PathVariable Integer id) {
        var pedido = pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        if (!pedido.estado.equals("PENDIENTE")) throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido ya fue atendido");
        var cliente = catalogo.clientes().stream().filter(c -> pedido.documento.equals(c.documento())).findFirst()
                .orElseGet(() -> catalogo.crearCliente(new CatalogoFeign.NuevoCliente(pedido.nombre, pedido.documento, pedido.telefono)));
        // Primero se marca el pedido (@Version evita atenderlo dos veces a la vez).
        pedido.estado = "ATENDIDO";
        var marcado = pedidos.saveAndFlush(pedido);
        try {
            var items = marcado.detalles.stream().map(d -> new VentaService.Item(d.productoId, d.cantidad)).toList();
            marcado.ventaId = ventas.registrar(new VentaService.Solicitud(cliente.id(), items)).id;
        } catch (RuntimeException e) {
            marcado.estado = "PENDIENTE";
            pedidos.save(marcado);
            throw e;
        }
        return pedidos.save(marcado);
    }
}
