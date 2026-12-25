package com.ejemplo.msgatewayserver;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Control de acceso en la puerta de entrada: visitantes leen la tienda, clientes piden y el administrador gestiona. */
@Component
public class SeguridadFilter implements GlobalFilter, Ordered {
    @Value("${app.secreto}") private String secreto;

    /** Debe revisar la ruta original, antes de que otros filtros la reescriban. */
    @Override
    public int getOrder() { return Ordered.HIGHEST_PRECEDENCE; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        var request = exchange.getRequest();
        String ruta = request.getPath().value();
        var metodo = request.getMethod();
        String[] usuario = leer(request.getHeaders().getFirst("Authorization")); // correo, nombre, rol, vence

        boolean publico = metodo == HttpMethod.OPTIONS || ruta.startsWith("/auth/") || ruta.startsWith("/docs/")
                || (metodo == HttpMethod.GET && ruta.matches("/(categoria|producto|servicio|historia|inventario)(/\\d+)?"));
        boolean deCliente = (metodo == HttpMethod.POST && ruta.equals("/pedido")) || (metodo == HttpMethod.GET && ruta.equals("/pedido/mios"));

        if (!publico) {
            if (usuario == null) return rechazar(exchange, HttpStatus.UNAUTHORIZED, "Inicia sesión para continuar");
            if (!deCliente && !"ADMIN".equals(usuario[2])) return rechazar(exchange, HttpStatus.FORBIDDEN, "Solo el administrador puede hacer esto");
        }
        // Las cabeceras de identidad las pone solo el Gateway.
        var limpio = request.mutate().headers(h -> {
            h.remove("X-Usuario");
            h.remove("X-Nombre");
            if (usuario != null) {
                h.set("X-Usuario", usuario[0]);
                h.set("X-Nombre", URLEncoder.encode(usuario[1], StandardCharsets.UTF_8));
            }
        }).build();
        return chain.filter(exchange.mutate().request(limpio).build());
    }

    private String[] leer(String cabecera) {
        if (cabecera == null || !cabecera.startsWith("Bearer ")) return null;
        try {
            String[] partes = cabecera.substring(7).split("\\.");
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] firma = mac.doFinal(partes[0].getBytes(StandardCharsets.UTF_8));
            if (!MessageDigest.isEqual(firma, Base64.getUrlDecoder().decode(partes[1]))) return null;
            String[] datos = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8).split("\n");
            return Long.parseLong(datos[3]) > Instant.now().getEpochSecond() ? datos : null;
        } catch (Exception e) {
            return null;
        }
    }

    private Mono<Void> rechazar(ServerWebExchange exchange, HttpStatus estado, String mensaje) {
        var response = exchange.getResponse();
        response.setStatusCode(estado);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        var cuerpo = response.bufferFactory().wrap(("{\"mensaje\":\"" + mensaje + "\"}").getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(cuerpo));
    }
}
