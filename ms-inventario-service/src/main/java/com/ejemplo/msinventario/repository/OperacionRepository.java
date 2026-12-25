package com.ejemplo.msinventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.msinventario.entity.*;

public interface OperacionRepository extends JpaRepository<Operacion, String> { }
