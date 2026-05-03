package com.shooter.hooks;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shooter.context.CallRecord;
import com.shooter.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hooks del ciclo de vida de Cucumber para Shooter.
 * <p>
 * - {@code @Before}: inicializa el escenario con información de contexto.
 * - {@code @After}: adjunta el log de llamadas al informe Cucumber del escenario.
 * - {@code @AfterAll}: imprime un resumen global de todas las llamadas al finalizar la suite.
 */
@Slf4j
@RequiredArgsConstructor
public class ShooterHooks {

    private final ScenarioContext context;
    private final ObjectMapper    objectMapper;

    /**
     * Registro global acumulado a través de todos los escenarios de la suite.
     * Es estático porque AfterAll no puede inyectar beans de Spring.
     */
    private static final List<CallRecord> GLOBAL_CALL_LOG = Collections.synchronizedList(new ArrayList<>());

    // ──────────────────────────────────────────────────────────────────────────
    // Before
    // ──────────────────────────────────────────────────────────────────────────

    @Before
    public void beforeScenario(Scenario scenario) {
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("[SHOOTER] ▶ INICIO escenario: {}", scenario.getName());
        log.info("[SHOOTER]   Tags: {}", scenario.getSourceTagNames());
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // After
    // ──────────────────────────────────────────────────────────────────────────

    @After
    public void afterScenario(Scenario scenario) {
        List<CallRecord> calls = context.getCallLog();

        // Acumula en el registro global
        GLOBAL_CALL_LOG.addAll(calls);

        // Adjunta el resumen de llamadas al informe HTML de Cucumber (aparece en el detalle del escenario)
        if (!calls.isEmpty()) {
            scenario.attach(buildScenarioAttachment(calls), "text/plain", "Llamadas REST registradas");
        }

        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("[SHOOTER] ■ FIN escenario: {} → {}",
                scenario.getName(), scenario.getStatus());
        log.info("[SHOOTER]   Llamadas realizadas: {}", calls.size());
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // AfterAll — resumen global
    // ──────────────────────────────────────────────────────────────────────────

    @AfterAll
    public static void afterAllScenarios() {
        long total    = GLOBAL_CALL_LOG.size();
        long exitosas = GLOBAL_CALL_LOG.stream().filter(CallRecord::isSuccess).count();
        long errores  = total - exitosas;

        log.info("╔═══════════════════════════════════════════════════════════╗");
        log.info("║          SHOOTER — RESUMEN GLOBAL DE LLAMADAS REST        ║");
        log.info("╠═══════════════════════════════════════════════════════════╣");
        log.info("║  Total llamadas : {:>5}                                   ║", total);
        log.info("║  Exitosas (2xx) : {:>5}                                   ║", exitosas);
        log.info("║  Errores (4/5xx): {:>5}                                   ║", errores);
        log.info("╠═══════════════════════════════════════════════════════════╣");

        GLOBAL_CALL_LOG.forEach(record ->
            log.info("║  [{} {}] {} → HTTP {}",
                    record.isSuccess() ? "✓" : "✗",
                    record.getMethod(),
                    record.getUrl(),
                    record.getHttpStatus())
        );

        log.info("╚═══════════════════════════════════════════════════════════╝");
        log.info("[SHOOTER] Informe HTML generado en: target/cucumber-reports/cucumber.html");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Helper
    // ──────────────────────────────────────────────────────────────────────────

    private String buildScenarioAttachment(List<CallRecord> calls) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REGISTRO DE LLAMADAS REST (Shooter) ===\n\n");

        for (int i = 0; i < calls.size(); i++) {
            CallRecord c = calls.get(i);
            sb.append(String.format("--- Llamada #%d ----%n", i + 1));
            sb.append(String.format("  Timestamp  : %s%n", c.getTimestamp()));
            sb.append(String.format("  Método     : %s%n", c.getMethod()));
            sb.append(String.format("  URL        : %s%n", c.getUrl()));
            if (c.getRequestBody() != null) {
                sb.append(String.format("  Request    : %s%n", c.getRequestBody()));
            }
            sb.append(String.format("  HTTP Status: %d%n", c.getHttpStatus()));
            sb.append(String.format("  Response   : %s%n", c.getResponseBody()));
            sb.append(String.format("  Resultado  : %s%n%n", c.isSuccess() ? "ÉXITO" : "ERROR"));
        }

        return sb.toString();
    }
}
