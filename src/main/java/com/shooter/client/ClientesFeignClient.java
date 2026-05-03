package com.shooter.client;

import com.shooter.client.api.V1Api;
import com.shooter.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * FeignClient que implementa V1Api (generada por openapi-generator).
 * <p>
 * La URL base se toma de la propiedad shooter.target.base-url,
 * que se extrae del bloque servers: del openapi.yaml.
 */
@FeignClient(
        name    = "clientes-api",
        url     = "${shooter.target.base-url}",
        configuration = FeignConfig.class
)
public interface ClientesFeignClient extends V1Api {
}
