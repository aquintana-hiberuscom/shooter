package com.shooter.config;

/**
 * Excepción personalizada de Shooter que encapsula respuestas HTTP de error (4xx / 5xx).
 * <p>
 * El ErrorDecoder de Feign la lanza en lugar de FeignException para que los
 * Step Definitions puedan capturarla y verificar status + body sin que el test
 * falle de forma inesperada.
 */
public class ShooterFeignException extends RuntimeException {

    private final int    httpStatus;
    private final String responseBody;

    public ShooterFeignException(int httpStatus, String responseBody) {
        super("HTTP " + httpStatus);
        this.httpStatus   = httpStatus;
        this.responseBody = responseBody;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
