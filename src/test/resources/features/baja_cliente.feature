# language: es
@clientes @baja
Feature: Baja de clientes
  Como sistema de acceptance tests
  Quiero verificar que el endpoint DELETE /v1/clientes/{id} funciona correctamente
  Para garantizar que la baja de clientes sigue siendo correcta tras una migración

  @smoke @happy-path
  Scenario: Dar de baja un cliente activo
    Given existe un cliente con nombre "Fernando" apellidos "Castro" y email "fernando.castro@test.com"
    When doy de baja al cliente
    Then el código de respuesta es 200
    And la respuesta es exitosa
    And el cliente está inactivo
    And el campo "motivo" de la respuesta es "null"

  @happy-path
  Scenario: Dar de baja un cliente con motivo explícito
    Given existe un cliente con nombre "Elena" apellidos "Vidal" y email "elena.vidal@test.com"
    When doy de baja al cliente con motivo "Solicitud del cliente"
    Then el código de respuesta es 200
    And el cliente está inactivo
    And el campo "motivo" de la respuesta es "Solicitud del cliente"

  @error-path
  Scenario: Intentar dar de baja un cliente inexistente
    When intento dar de baja al cliente con id "00000000-0000-0000-0000-000000000000"
    Then el código de respuesta es 404
    And la respuesta es un error del cliente
    And el body de respuesta contiene "NOT_FOUND"

  @error-path
  Scenario: Intentar dar de baja un cliente que ya está dado de baja
    Given existe un cliente con nombre "Roberto" apellidos "Molina" y email "roberto.molina@test.com"
    When doy de baja al cliente
    And intento dar de baja al cliente nuevamente
    Then el código de respuesta es 409
    And el body de respuesta contiene "CONFLICT"

  @happy-path
  Scenario: Flujo completo crear, modificar y dar de baja
    When creo un cliente con nombre "Carmen" apellidos "Ibáñez" y email "carmen.ibanez@test.com"
    Then el código de respuesta es 201
    And la respuesta contiene un id generado
    When modifico el teléfono del cliente al "+34611223344"
    Then el código de respuesta es 200
    And el campo "telefono" de la respuesta es "+34611223344"
    When doy de baja al cliente con motivo "Fin de ciclo de vida del test"
    Then el código de respuesta es 200
    And el cliente está inactivo
