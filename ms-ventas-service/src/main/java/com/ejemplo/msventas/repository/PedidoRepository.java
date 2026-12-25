package com.ejemplo.msventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.msventas.entity.Pedido;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByCorreoOrderByIdDesc(String correo);
}
