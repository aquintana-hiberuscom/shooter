# language: es
@clientes @modificacion
Feature: Modificación de clientes
  Como sistema de acceptance tests
  Quiero verificar que el endpoint PUT /v1/clientes/{id} funciona correctamente
  Para garantizar que la modificación de clientes sigue siendo correcta tras una migración

  @smoke @happy-path
  Scenario: Modificar el teléfono de un cliente existente
    Given existe un cliente con nombre "Ana" apellidos "López García" y email "ana.lopez@test.com"
    When modifico el teléfono del cliente al "+34699999999"
    Then el código de respuesta es 200
    And la respuesta es exitosa
    And el campo "telefono" de la respuesta es "+34699999999"
    And el campo "nombre" de la respuesta es "Ana"
    And el cliente está activo

  @happy-path
  Scenario: Modificar el nombre de un cliente existente
    Given existe un cliente con nombre "Luis" apellidos "Fernández" y email "luis.fernandez@test.com"
    When modifico el nombre del cliente a "Luis Miguel"
    Then el código de respuesta es 200
    And el campo "nombre" de la respuesta es "Luis Miguel"
    And el campo "apellidos" de la respuesta es "Fernández"

  @happy-path
  Scenario: Modificar nombre y apellidos simultáneamente
    Given existe un cliente con nombre "Rosa" apellidos "Pérez" y email "rosa.perez@test.com"
    When modifico el nombre a "Rosa María" y los apellidos a "Pérez González"
    Then el código de respuesta es 200
    And el campo "nombre" de la respuesta es "Rosa María"
    And el campo "apellidos" de la respuesta es "Pérez González"

  @happy-path
  Scenario: Modificar la fecha de nacimiento de un cliente
    Given existe un cliente con nombre "Tomás" apellidos "Herrero" y email "tomas.herrero@test.com"
    When modifico la fecha de nacimiento del cliente a "1988-11-30"
    Then el código de respuesta es 200
    And el campo "fechaNacimiento" de la respuesta es "1988-11-30"

  @error-path
  Scenario: Intentar modificar un cliente que no existe
    When intento modificar el cliente con id "00000000-0000-0000-0000-000000000000"
    Then el código de respuesta es 404
    And la respuesta es un error del cliente
    And el body de respuesta contiene "NOT_FOUND"
