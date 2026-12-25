package com.ejemplo.mscatalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscatalogo.entity.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> { }
