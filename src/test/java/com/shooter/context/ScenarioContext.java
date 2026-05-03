package com.shooter.context;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contexto compartido entre todos los Step Definitions de un escenario Cucumber.
 * <p>
 * Responsabilidades:
 * <ul>
 *   <li>Almacena la última respuesta HTTP (status + body) para que los Then-steps puedan verificarla.</li>
 *   <li>Acumula el registro de todas las llamadas del escenario para el informe final.</li>
 *   <li>Permite compartir datos entre steps (ej: el ID del cliente creado en un Given usado en un When).</li>
 * </ul>
 *
 * Al ser @ScenarioScope, Spring crea una instancia nueva por cada escenario Cucumber.
 */
@Slf4j
@Component
@ScenarioScope
@RequiredArgsConstructor
public class ScenarioContext {

    private final ObjectMapper objectMapper;

    // ──────────────────────────────────────────────────────────────────────────
    // Última respuesta HTTP recibida
    // ──────────────────────────────────────────────────────────────────────────

    /** HTTP status de la última llamada (éxito o error). */
    @Getter
    private int lastHttpStatus;

    /** Body de la última respuesta como String JSON. */
    @Getter
    private String lastResponseBody;

    /** Indica si la última llamada terminó en error (4xx / 5xx capturado). */
    @Getter
    private boolean lastCallWasError;

    // ──────────────────────────────────────────────────────────────────────────
    // Almacén clave-valor para compartir datos entre steps
    // ──────────────────────────────────────────────────────────────────────────

    private final Map<String, Object> sharedData = new ConcurrentHashMap<>();

    // ──────────────────────────────────────────────────────────────────────────
    // Registro acumulado de llamadas (para el informe)
    // ──────────────────────────────────────────────────────────────────────────

    @Getter
    private final List<CallRecord> callLog = new ArrayList<>();

    // ──────────────────────────────────────────────────────────────────────────
    // API pública
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Registra una respuesta exitosa (2xx).
     *
     * @param method       Método HTTP (POST, PUT, DELETE…)
     * @param url          URL completa llamada
     * @param requestBody  Body enviado (puede ser null)
     * @param httpStatus   Código de respuesta
     * @param responseBody Body recibido como String JSON
     */
    public void registerSuccess(String method, String url, Object requestBody,
                                int httpStatus, Object responseBody) {
        this.lastHttpStatus    = httpStatus;
        this.lastResponseBody  = toJson(responseBody);
        this.lastCallWasError  = false;

        callLog.add(CallRecord.builder()
                .timestamp(Instant.now())
                .method(method)
                .url(url)
                .requestBody(toJson(requestBody))
                .httpStatus(httpStatus)
                .responseBody(this.lastResponseBody)
                .success(true)
                .build());

        log.info("[SHOOTER] {} {} -> {} | body: {}", method, url, httpStatus, this.lastResponseBody);
    }

    /**
     * Registra una respuesta de error (4xx / 5xx).
     *
     * @param method       Método HTTP
     * @param url          URL completa llamada
     * @param requestBody  Body enviado (puede ser null)
     * @param httpStatus   Código de error HTTP
     * @param responseBody Body de error recibido
     */
    public void registerError(String method, String url, Object requestBody,
                              int httpStatus, String responseBody) {
        this.lastHttpStatus    = httpStatus;
        this.lastResponseBody  = responseBody;
        this.lastCallWasError  = true;

        callLog.add(CallRecord.builder()
                .timestamp(Instant.now())
                .method(method)
                .url(url)
                .requestBody(toJson(requestBody))
                .httpStatus(httpStatus)
                .responseBody(responseBody)
                .success(false)
                .build());

        log.warn("[SHOOTER] {} {} -> {} (ERROR) | body: {}", method, url, httpStatus, responseBody);
    }

    /**
     * Guarda un valor en el almacén compartido entre steps.
     * Útil para pasar el ID de un recurso creado a un step posterior.
     *
     * @param key   Clave identificativa (ej: "clienteId")
     * @param value Valor a guardar
     */
    public void put(String key, Object value) {
        sharedData.put(key, value);
    }

    /**
     * Recupera un valor del almacén compartido entre steps.
     *
     * @param key Clave
     * @return El valor, o null si no existe
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) sharedData.get(key);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Helpers privados
    // ──────────────────────────────────────────────────────────────────────────

    private String toJson(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String s) return s;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }
}
