package com.ejemplo.msinventario.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;

/** Un movimiento de almacén. La referencia evita aplicarlo dos veces. */
@Entity
public class Operacion {
    @Id
    public String referencia;
    @Version
    public Long version;
    public String tipo;
    public boolean anulada;
    public Instant fecha = Instant.now();
    @ElementCollection(fetch = FetchType.EAGER)
    public List<Linea> lineas = new ArrayList<>();
}
