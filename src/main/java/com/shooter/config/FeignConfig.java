package com.shooter.config;

import feign.Logger;
import feign.Request;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuración global de Feign para todos los clientes REST generados.
 * <p>
 * - Activa logging FULL para registrar request/response completos.
 * - Configura timeouts desde application.yml.
 * - Instala un ErrorDecoder que captura las respuestas de error sin lanzar excepción,
 *   permitiendo que los Step Definitions de Cucumber verifiquen el status code y el body.
 */
@Configuration
public class FeignConfig {

    @Value("${shooter.feign.connect-timeout-ms:5000}")
    private int connectTimeoutMs;

    @Value("${shooter.feign.read-timeout-ms:10000}")
    private int readTimeoutMs;

    /**
     * Nivel de log FULL: headers + body de request y response.
     * Esencial para el registro de llamadas del informe.
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    /**
     * Timeouts configurables.
     */
    @Bean
    public Request.Options feignRequestOptions() {
        return new Request.Options(
                connectTimeoutMs, TimeUnit.MILLISECONDS,
                readTimeoutMs,    TimeUnit.MILLISECONDS,
                true
        );
    }

    /**
     * ErrorDecoder que NO lanza excepción para errores HTTP 4xx/5xx.
     * Devuelve una ShooterFeignException con el status y el body,
     * que el ScenarioContext captura para las aserciones.
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return (methodKey, response) -> {
            String body = "";
            try {
                if (response.body() != null) {
                    body = new String(response.body().asInputStream().readAllBytes());
                }
            } catch (Exception ignored) {
            }
            return new com.shooter.config.ShooterFeignException(response.status(), body);
        };
    }
}
