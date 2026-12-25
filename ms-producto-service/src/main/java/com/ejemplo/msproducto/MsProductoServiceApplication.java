package com.ejemplo.msproducto;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Producto", version = "1.0", description = "Microservicio de producto"))
public class MsProductoServiceApplication {
    public static void main(String[] args) { // El Config Server indica MariaDB, pero la base es MySQL: sin esto no se agregan columnas nuevas.
        System.setProperty("spring.jpa.database-platform", "org.hibernate.dialect.MySQLDialect");
        SpringApplication.run(MsProductoServiceApplication.class, args); }
}
