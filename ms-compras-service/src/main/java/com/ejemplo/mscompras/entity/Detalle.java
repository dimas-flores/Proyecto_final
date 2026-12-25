package com.ejemplo.mscompras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Embeddable
public class Detalle {
    public Integer productoId;
    public String producto;
    public int cantidad;
    @Column(precision = 14, scale = 2)
    public BigDecimal precio;
}
