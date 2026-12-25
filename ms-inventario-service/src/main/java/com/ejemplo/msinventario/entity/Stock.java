package com.ejemplo.msinventario.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Stock {
    @Id
    public Integer productoId;
    public int cantidad;
}
