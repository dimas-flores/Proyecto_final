package com.ejemplo.mscompras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscompras.entity.*;

public interface CompraRepository extends JpaRepository<Compra, Integer> { }
