package com.ejemplo.msinventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.msinventario.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    /** Suma o resta de forma atómica; devuelve 0 si el stock quedaría negativo. */
    @Modifying
    @Query("update Stock s set s.cantidad = s.cantidad + :delta where s.productoId = :id and s.cantidad + :delta >= 0")
    int ajustar(@Param("id") Integer productoId, @Param("delta") int delta);
}
