package com.shooter.context;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Registro inmutable de una llamada REST realizada durante un escenario.
 * Se acumula en el ScenarioContext y se vuelca al informe al final de la suite.
 */
@Getter
@Builder
public class CallRecord {

    /** Momento exacto en que se realizó la llamada. */
    private final Instant timestamp;

    /** Método HTTP: POST, PUT, DELETE, GET… */
    private final String method;

    /** URL completa incluyendo path params y query params. */
    private final String url;

    /** Body enviado en la request (serializado como JSON String). Null si no aplica. */
    private final String requestBody;

    /** Código HTTP recibido en la respuesta. */
    private final int httpStatus;

    /** Body recibido en la respuesta (serializado como JSON String). */
    private final String responseBody;

    /** true si el status es 2xx; false si es 4xx o 5xx. */
    private final boolean success;
}
