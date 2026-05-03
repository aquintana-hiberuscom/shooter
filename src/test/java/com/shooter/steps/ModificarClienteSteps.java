package com.shooter.steps;

import com.shooter.client.ClientesFeignClient;
import com.shooter.client.model.ClienteResponse;
import com.shooter.client.model.ClienteUpdateRequest;
import com.shooter.config.ShooterFeignException;
import com.shooter.context.ScenarioContext;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class ModificarClienteSteps {

    private final ClientesFeignClient clientesApi;
    private final ScenarioContext     context;

    @Value("${shooter.target.base-url}")
    private String baseUrl;

    @When("modifico el teléfono del cliente al {string}")
    public void modificoElTelefonoDelCliente(String nuevoTelefono) {
        ejecutarModificarCliente(context.get("clienteId"),
                new ClienteUpdateRequest().telefono(nuevoTelefono));
    }

    @When("modifico el nombre del cliente a {string}")
    public void modificoElNombreDelCliente(String nuevoNombre) {
        ejecutarModificarCliente(context.get("clienteId"),
                new ClienteUpdateRequest().nombre(nuevoNombre));
    }

    @When("modifico el nombre a {string} y los apellidos a {string}")
    public void modificoNombreYApellidos(String nuevoNombre, String nuevosApellidos) {
        ejecutarModificarCliente(context.get("clienteId"),
                new ClienteUpdateRequest().nombre(nuevoNombre).apellidos(nuevosApellidos));
    }

    @When("intento modificar el cliente con id {string}")
    public void intentoModificarClienteConId(String id) {
        ejecutarModificarCliente(id, new ClienteUpdateRequest().telefono("+34600000000"));
    }

    @When("modifico la fecha de nacimiento del cliente a {string}")
    public void modificoFechaNacimientoDelCliente(String nuevaFecha) {
        ejecutarModificarCliente(context.get("clienteId"),
                new ClienteUpdateRequest().fechaNacimiento(LocalDate.parse(nuevaFecha)));
    }

    private void ejecutarModificarCliente(String clienteId, ClienteUpdateRequest request) {
        String url = baseUrl + "/v1/clientes/" + clienteId;
        try {
            UUID id = UUID.fromString(clienteId);
            ResponseEntity<ClienteResponse> response = clientesApi.modificarCliente(id, request);
            context.registerSuccess("PUT", url, request, response.getStatusCode().value(), response.getBody());
        } catch (ShooterFeignException e) {
            context.registerError("PUT", url, request, e.getHttpStatus(), e.getResponseBody());
        } catch (IllegalArgumentException e) {
            context.registerError("PUT", url, request, 400,
                    "{\"codigo\":\"INVALID_ID\",\"mensaje\":\"UUID inválido: " + clienteId + "\"}");
        }
    }
}
