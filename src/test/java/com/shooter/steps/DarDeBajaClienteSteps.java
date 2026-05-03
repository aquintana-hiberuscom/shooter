package com.shooter.steps;

import com.shooter.client.ClientesFeignClient;
import com.shooter.client.model.BajaResponse;
import com.shooter.config.ShooterFeignException;
import com.shooter.context.ScenarioContext;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class DarDeBajaClienteSteps {

    private final ClientesFeignClient clientesApi;
    private final ScenarioContext     context;

    @Value("${shooter.target.base-url}")
    private String baseUrl;

    @When("doy de baja al cliente")
    public void doyDeBajaAlCliente() {
        ejecutarDarDeBaja(context.get("clienteId"), null);
    }

    @When("doy de baja al cliente con motivo {string}")
    public void doyDeBajaAlClienteConMotivo(String motivo) {
        ejecutarDarDeBaja(context.get("clienteId"), motivo);
    }

    @When("intento dar de baja al cliente con id {string}")
    public void intentoDarDeBajaClienteConId(String id) {
        ejecutarDarDeBaja(id, null);
    }

    @When("intento dar de baja al cliente nuevamente")
    public void intentoDarDeBajaClienteNuevamente() {
        ejecutarDarDeBaja(context.get("clienteId"), "Segunda baja — debe provocar 409");
    }

    private void ejecutarDarDeBaja(String clienteId, String motivo) {
        String url = baseUrl + "/v1/clientes/" + clienteId
                     + (motivo != null ? "?motivo=" + motivo : "");
        try {
            UUID id = UUID.fromString(clienteId);
            ResponseEntity<BajaResponse> response = clientesApi.darDeBajaCliente(id, motivo);
            context.registerSuccess("DELETE", url, null, response.getStatusCode().value(), response.getBody());
        } catch (ShooterFeignException e) {
            context.registerError("DELETE", url, null, e.getHttpStatus(), e.getResponseBody());
        } catch (IllegalArgumentException e) {
            context.registerError("DELETE", url, null, 400,
                    "{\"codigo\":\"INVALID_ID\",\"mensaje\":\"UUID inválido: " + clienteId + "\"}");
        }
    }
}
