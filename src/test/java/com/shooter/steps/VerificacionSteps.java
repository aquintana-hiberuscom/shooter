package com.shooter.steps;

import com.jayway.jsonpath.JsonPath;
import com.shooter.context.ScenarioContext;
import io.cucumber.java.en.Then;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step Definitions de verificación (Then).
 * <p>
 * Son completamente genéricos: verifican el status HTTP y campos del body
 * de cualquier llamada REST, independientemente del endpoint llamado.
 * <p>
 * Usan JsonPath para navegar el body de respuesta de forma expresiva.
 */
@Slf4j
@RequiredArgsConstructor
public class VerificacionSteps {

    private final ScenarioContext context;

    // ──────────────────────────────────────────────────────────────────────────
    // Verificación de status HTTP
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Verifica que el código HTTP de la última respuesta es el esperado.
     * Uso en .feature:
     *   Then el código de respuesta es 201
     *   Then el código de respuesta es 404
     */
    @Then("el código de respuesta es {int}")
    public void elCodigoDeRespuestaEs(int expectedStatus) {
        assertThat(context.getLastHttpStatus())
                .as("Código HTTP de respuesta esperado: %d, recibido: %d\nBody: %s",
                        expectedStatus, context.getLastHttpStatus(), context.getLastResponseBody())
                .isEqualTo(expectedStatus);
    }

    /**
     * Verifica que la respuesta fue exitosa (2xx).
     * Uso en .feature:
     *   Then la respuesta es exitosa
     */
    @Then("la respuesta es exitosa")
    public void laRespuestaEsExitosa() {
        assertThat(context.getLastHttpStatus())
                .as("Se esperaba una respuesta 2xx pero se recibió: %d\nBody: %s",
                        context.getLastHttpStatus(), context.getLastResponseBody())
                .isBetween(200, 299);
    }

    /**
     * Verifica que la respuesta fue un error de cliente (4xx).
     * Uso en .feature:
     *   Then la respuesta es un error del cliente
     */
    @Then("la respuesta es un error del cliente")
    public void laRespuestaEsUnErrorDelCliente() {
        assertThat(context.getLastHttpStatus())
                .as("Se esperaba una respuesta 4xx pero se recibió: %d\nBody: %s",
                        context.getLastHttpStatus(), context.getLastResponseBody())
                .isBetween(400, 499);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Verificación de campos del body con JsonPath
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Verifica que un campo del body de respuesta tiene un valor concreto.
     * Uso en .feature:
     *   Then el campo "nombre" de la respuesta es "Juan"
     *   Then el campo "estado" de la respuesta es "ACTIVO"
     */
    @Then("el campo {string} de la respuesta es {string}")
    public void elCampoDeRespuestaEs(String jsonPath, String expectedValue) {
        String body = context.getLastResponseBody();
        assertThat(body)
                .as("El body de respuesta es nulo o vacío")
                .isNotBlank();

        Object actualValue = JsonPath.read(body, toJsonPath(jsonPath));
        assertThat(actualValue)
                .as("Valor del campo '%s': esperado '%s', recibido '%s'\nBody completo: %s",
                        jsonPath, expectedValue, actualValue, body)
                .hasToString(expectedValue);
    }

    /**
     * Verifica que un campo numérico del body tiene el valor esperado.
     * Uso en .feature:
     *   Then el campo "edad" de la respuesta es el número 35
     */
    @Then("el campo {string} de la respuesta es el número {int}")
    public void elCampoDeRespuestaEsElNumero(String jsonPath, int expectedValue) {
        String body = context.getLastResponseBody();
        assertThat(body).isNotBlank();

        Object actualValue = JsonPath.read(body, toJsonPath(jsonPath));
        assertThat(actualValue)
                .as("Valor numérico del campo '%s': esperado %d, recibido %s\nBody: %s",
                        jsonPath, expectedValue, actualValue, body)
                .isEqualTo(expectedValue);
    }

    /**
     * Verifica que el body de respuesta contiene un texto concreto.
     * Uso en .feature:
     *   Then el body de respuesta contiene "VALIDATION_ERROR"
     */
    @Then("el body de respuesta contiene {string}")
    public void elBodyDeRespuestaContiene(String texto) {
        assertThat(context.getLastResponseBody())
                .as("El body de respuesta debería contener '%s'\nBody recibido: %s",
                        texto, context.getLastResponseBody())
                .contains(texto);
    }

    /**
     * Verifica que el campo "id" de la respuesta no es nulo ni vacío.
     * Uso en .feature:
     *   Then la respuesta contiene un id generado
     */
    @Then("la respuesta contiene un id generado")
    public void laRespuestaContieneUnIdGenerado() {
        String body = context.getLastResponseBody();
        assertThat(body).isNotBlank();

        Object id = JsonPath.read(body, "$.id");
        assertThat(id)
                .as("El campo 'id' debería existir y no ser nulo\nBody: %s", body)
                .isNotNull();
        assertThat(id.toString())
                .as("El campo 'id' no debería estar vacío")
                .isNotBlank();

        // Guardamos el id para que steps posteriores lo puedan usar
        context.put("clienteId", id.toString());
    }

    /**
     * Verifica que el campo "estado" de la respuesta es ACTIVO.
     * Uso en .feature:
     *   Then el cliente está activo
     */
    @Then("el cliente está activo")
    public void elClienteEstaActivo() {
        elCampoDeRespuestaEs("estado", "ACTIVO");
    }

    /**
     * Verifica que el campo "estado" de la respuesta es INACTIVO.
     * Uso en .feature:
     *   Then el cliente está inactivo
     */
    @Then("el cliente está inactivo")
    public void elClienteEstaInactivo() {
        elCampoDeRespuestaEs("estado", "INACTIVO");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Helper
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Normaliza el path al formato JsonPath si el usuario omitió el "$."
     * Ejemplos:
     *   "nombre"        -> "$.nombre"
     *   "$.nombre"      -> "$.nombre"
     *   "direccion.cp"  -> "$.direccion.cp"
     */
    private String toJsonPath(String path) {
        return path.startsWith("$") ? path : "$." + path;
    }
}
