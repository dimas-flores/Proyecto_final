package com.ejemplo.msusuarios.entity;

import jakarta.persistence.*;

@Entity
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    @Column(unique = true)
    public String correo;
    public String nombre;
    public String clave;
    public String rol;
}
