package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Proveedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    @NotBlank @Size(max = 100)
    public String nombre;
    /** DNI o RUC. */
    @NotBlank @Pattern(regexp = "\\d{8}|\\d{11}", message = "debe tener 8 (DNI) u 11 (RUC) dígitos")
    @Column(unique = true)
    public String documento;
    public String telefono;
}
