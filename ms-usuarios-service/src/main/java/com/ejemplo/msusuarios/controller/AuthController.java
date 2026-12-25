package com.ejemplo.msusuarios.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import com.ejemplo.msusuarios.entity.Usuario;
import com.ejemplo.msusuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Registro e inicio de sesión. Las claves se guardan cifradas (BCrypt) y el token va firmado (HMAC). */
@RestController
@RequestMapping("/auth")
public class AuthController {
    public record Registro(@NotBlank String nombre, @NotBlank @Email String correo, @NotBlank @Size(min = 8, max = 60) String clave) { }
    public record Acceso(@NotBlank String correo, @NotBlank String clave) { }
    public record Sesion(String token, String nombre, String rol) { }

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();
    @Value("${app.secreto}") private String secreto;

    public AuthController(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    @Bean
    ApplicationRunner crearAdministrador(@Value("${app.admin.correo}") String correo, @Value("${app.admin.clave}") String clave) {
        return args -> { if (usuarios.findByCorreo(correo).isEmpty()) crear("Administrador", correo, clave, "ADMIN"); };
    }

    @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED)
    public Sesion registrar(@Valid @RequestBody Registro datos) {
        String correo = datos.correo().trim().toLowerCase();
        if (usuarios.findByCorreo(correo).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        return sesion(crear(datos.nombre().trim(), correo, datos.clave(), "CLIENTE"));
    }

    @PostMapping("/login")
    public Sesion entrar(@Valid @RequestBody Acceso datos) {
        var u = usuarios.findByCorreo(datos.correo().trim().toLowerCase())
                .filter(x -> cifrador.matches(datos.clave(), x.clave))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return sesion(u);
    }

    private Usuario crear(String nombre, String correo, String clave, String rol) {
        var u = new Usuario();
        u.nombre = nombre.replace("\n", " ");
        u.correo = correo;
        u.clave = cifrador.encode(clave);
        u.rol = rol;
        return usuarios.save(u);
    }

    private Sesion sesion(Usuario u) {
        var b64 = Base64.getUrlEncoder().withoutPadding();
        String datos = u.correo + "\n" + u.nombre + "\n" + u.rol + "\n" + Instant.now().plusSeconds(8 * 3600).getEpochSecond();
        String cuerpo = b64.encodeToString(datos.getBytes(StandardCharsets.UTF_8));
        try {
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return new Sesion(cuerpo + "." + b64.encodeToString(mac.doFinal(cuerpo.getBytes(StandardCharsets.UTF_8))), u.nombre, u.rol);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
