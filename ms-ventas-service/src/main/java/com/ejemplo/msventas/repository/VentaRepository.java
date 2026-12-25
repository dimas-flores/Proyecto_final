package com.ejemplo.msventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.msventas.entity.*;

public interface VentaRepository extends JpaRepository<Venta, Integer> { }
