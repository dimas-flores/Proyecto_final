package com.ejemplo.msgatewayserver;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Rutas declaradas en código: se suman a las que llegan del config server.
 * order(-1) hace que /producto vaya a catálogo aunque exista la ruta antigua.
 */
@Configuration
public class RutasConfig {
    @Bean
    RouteLocator rutas(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("catalogo", r -> r.order(-1).path("/cliente/**", "/proveedor/**", "/servicio/**", "/historia/**").uri("lb://ms-catalogo-service"))
                .route("inventario", r -> r.order(-1).path("/inventario/**").uri("lb://ms-inventario-service"))
                .route("caja", r -> r.order(-1).path("/caja/**").uri("lb://ms-caja-service"))
                .route("compras", r -> r.order(-1).path("/compra/**").uri("lb://ms-compras-service"))
                .route("ventas", r -> r.order(-1).path("/venta/**", "/pedido/**").uri("lb://ms-ventas-service"))
                .route("usuarios", r -> r.order(-1).path("/auth/**").uri("lb://ms-usuarios-service"))
                .build();
    }
}
