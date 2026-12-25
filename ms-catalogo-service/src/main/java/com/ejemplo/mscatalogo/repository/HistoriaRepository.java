package com.ejemplo.mscatalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscatalogo.entity.Historia;

public interface HistoriaRepository extends JpaRepository<Historia, Integer> { }
