package com.ejemplo.mscompras;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsComprasServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MsComprasServiceApplication.class, args); }
}
