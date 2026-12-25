package com.ejemplo.msventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    @Version
    public Long version;
    public String correo;
    public String nombre;
    public String documento;
    public String telefono;
    public Instant fecha = Instant.now();
    @Column(precision = 14, scale = 2)
    public BigDecimal total = BigDecimal.ZERO;
    /** PENDIENTE o ATENDIDO. */
    public String estado = "PENDIENTE";
    public Integer ventaId;
    @ElementCollection(fetch = FetchType.EAGER)
    public List<Detalle> detalles = new ArrayList<>();
}
