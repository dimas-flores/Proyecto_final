package com.ejemplo.msventas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsVentasServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MsVentasServiceApplication.class, args); }
}
