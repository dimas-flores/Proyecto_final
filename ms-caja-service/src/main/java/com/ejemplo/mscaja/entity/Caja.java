package com.ejemplo.mscaja.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
public class Caja {
    @Id
    public Integer id = 1;
    @Column(precision = 14, scale = 2)
    public BigDecimal saldo = BigDecimal.ZERO;
}
