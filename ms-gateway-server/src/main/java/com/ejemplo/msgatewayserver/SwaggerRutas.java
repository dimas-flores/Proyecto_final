package com.ejemplo.msgatewayserver;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Trae la documentación de cada microservicio (balanceada con lb://) y cambia la
 * dirección del servidor para que "Try it out" también pase por el Gateway.
 */
@Configuration
public class SwaggerRutas {
    @Bean
    RouteLocator documentacion(RouteLocatorBuilder builder) {
        var rutas = builder.routes();
        for (String servicio : new String[] {"catalogo", "producto", "inventario", "caja", "compras", "ventas", "usuarios"}) {
            rutas.route("docs-" + servicio, r -> r.path("/docs/" + servicio)
                    .filters(f -> f.setPath("/v3/api-docs")
                            .modifyResponseBody(String.class, String.class, (exchange, body) -> Mono.justOrEmpty(body)
                                    .map(json -> json.replaceFirst("\"servers\":\\[[^\\]]*\\]", "\"servers\":[{\"url\":\"/\"}],\"security\":[{\"bearer\":[]}]")
                            .replaceFirst("\"components\":\\{(?!})", "\"components\":{\"securitySchemes\":{\"bearer\":{\"type\":\"http\",\"scheme\":\"bearer\"}},"))))
                    .uri("lb://ms-" + servicio + "-service"));
        }
        return rutas.build();
    }
}
