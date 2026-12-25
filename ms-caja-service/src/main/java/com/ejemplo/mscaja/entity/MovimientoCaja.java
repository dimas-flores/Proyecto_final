package com.ejemplo.mscaja.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class MovimientoCaja {
    @Id
    public String referencia;
    @Version
    public Long version;
    public String tipo;
    @Column(precision = 14, scale = 2)
    public BigDecimal monto;
    public String concepto;
    public boolean anulado;
    public Instant fecha = Instant.now();
}
