package com.shooter.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shooter.client.ClientesFeignClient;
import com.shooter.client.model.ClienteRequest;
import com.shooter.client.model.ClienteResponse;
import com.shooter.config.ShooterFeignException;
import com.shooter.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

@Slf4j
@RequiredArgsConstructor
public class CrearClienteSteps {

    private final ClientesFeignClient clientesApi;
    private final ScenarioContext     context;
    private final ObjectMapper        objectMapper;

    @Value("${shooter.target.base-url}")
    private String baseUrl;

    @Given("existe un cliente con nombre {string} apellidos {string} y email {string}")
    public void existeUnClienteConNombreApellidosYEmail(String nombre, String apellidos, String email) {
        ClienteRequest request = new ClienteRequest()
                .nombre(nombre)
                .apellidos(apellidos)
                .email(email);

        String url = baseUrl + "/v1/clientes";
        try {
            ResponseEntity<ClienteResponse> response = clientesApi.crearCliente(request);
            ClienteResponse body = response.getBody();
            context.registerSuccess("POST", url, request, response.getStatusCode().value(), body);
            if (body != null && body.getId() != null) {
                context.put("clienteId", body.getId().toString());
            }
        } catch (ShooterFeignException e) {
            context.registerError("POST", url, request, e.getHttpStatus(), e.getResponseBody());
            throw new AssertionError("El Given 'existe un cliente' falló con HTTP "
                    + e.getHttpStatus() + ": " + e.getResponseBody());
        }
    }

    @When("creo un cliente con nombre {string} apellidos {string} y email {string}")
    public void creoUnClienteConNombreApellidosYEmail(String nombre, String apellidos, String email) {
        ClienteRequest request = new ClienteRequest()
                .nombre(nombre)
                .apellidos(apellidos)
                .email(email);
        ejecutarCrearCliente(request);
    }

    @When("creo un cliente con nombre {string} apellidos {string} email {string} telefono {string} y fecha de nacimiento {string}")
    public void creoUnClienteConTodosLosDatos(String nombre, String apellidos, String email,
                                               String telefono, String fechaNacimiento) {
        ClienteRequest request = new ClienteRequest()
                .nombre(nombre)
                .apellidos(apellidos)
                .email(email)
                .telefono(telefono)
                .fechaNacimiento(LocalDate.parse(fechaNacimiento));
        ejecutarCrearCliente(request);
    }

    @When("intento crear un cliente con nombre {string} apellidos {string} y sin email")
    public void intentoCrearClienteSinEmail(String nombre, String apellidos) {
        ClienteRequest request = new ClienteRequest()
                .nombre(nombre)
                .apellidos(apellidos);
        ejecutarCrearCliente(request);
    }

    @When("intento crear un cliente con email inválido {string}")
    public void intentoCrearClienteConEmailInvalido(String emailInvalido) {
        ClienteRequest request = new ClienteRequest()
                .nombre("Test")
                .apellidos("Test")
                .email(emailInvalido);
        ejecutarCrearCliente(request);
    }

    private void ejecutarCrearCliente(ClienteRequest request) {
        String url = baseUrl + "/v1/clientes";
        try {
            ResponseEntity<ClienteResponse> response = clientesApi.crearCliente(request);
            ClienteResponse body = response.getBody();
            context.registerSuccess("POST", url, request, response.getStatusCode().value(), body);
            if (body != null && body.getId() != null) {
                context.put("clienteId", body.getId().toString());
            }
        } catch (ShooterFeignException e) {
            context.registerError("POST", url, request, e.getHttpStatus(), e.getResponseBody());
        }
    }
}
