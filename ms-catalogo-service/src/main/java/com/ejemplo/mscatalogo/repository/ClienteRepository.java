package com.ejemplo.mscatalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscatalogo.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> { }
