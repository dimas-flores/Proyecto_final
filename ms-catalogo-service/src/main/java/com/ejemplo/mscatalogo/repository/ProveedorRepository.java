package com.ejemplo.mscatalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscatalogo.entity.Proveedor;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> { }
