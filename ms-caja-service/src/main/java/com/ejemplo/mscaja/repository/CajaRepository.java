package com.ejemplo.mscaja.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.mscaja.entity.*;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface CajaRepository extends JpaRepository<Caja, Integer> {
    /** Suma o resta de forma atómica; devuelve 0 si el saldo quedaría negativo. */
    @Modifying
    @Query("update Caja c set c.saldo = c.saldo + :delta where c.id = 1 and c.saldo + :delta >= 0")
    int ajustar(@Param("delta") BigDecimal delta);
}
