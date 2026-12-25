package com.ejemplo.mscompras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
public class Compra {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String referencia;
    public Integer proveedorId;
    public String proveedor;
    public Instant fecha = Instant.now();
    @Column(precision = 14, scale = 2)
    public BigDecimal total;
    /** PENDIENTE, CONFIRMADA, ANULADA o REVISAR. */
    public String estado = "PENDIENTE";
    @ElementCollection(fetch = FetchType.EAGER)
    public List<Detalle> detalles = new ArrayList<>();
}
