package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;

@Entity
public class Servicio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String titulo;
    @Column(length = 1000)
    public String descripcion;
}
