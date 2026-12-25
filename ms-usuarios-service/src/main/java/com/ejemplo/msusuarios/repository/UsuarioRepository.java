package com.ejemplo.msusuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ejemplo.msusuarios.entity.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreo(String correo);
}
