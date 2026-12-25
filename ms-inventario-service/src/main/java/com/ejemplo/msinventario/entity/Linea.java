package com.ejemplo.msinventario.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Embeddable
public record Linea(@NotNull Integer productoId, @Positive int cantidad) { }
