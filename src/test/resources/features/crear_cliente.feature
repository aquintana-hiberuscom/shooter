# language: es
@clientes @creacion
Feature: Creación de clientes
  Como sistema de acceptance tests
  Quiero verificar que el endpoint POST /v1/clientes funciona correctamente
  Para garantizar que la creación de clientes sigue siendo correcta tras una migración

  Background:
    # No hay precondición: la creación es la acción principal

  @smoke @happy-path
  Scenario: Crear un cliente con datos básicos obligatorios
    When creo un cliente con nombre "Juan" apellidos "García López" y email "juan.garcia@test.com"
    Then el código de respuesta es 201
    And la respuesta contiene un id generado
    And el campo "nombre" de la respuesta es "Juan"
    And el campo "apellidos" de la respuesta es "García López"
    And el campo "email" de la respuesta es "juan.garcia@test.com"
    And el cliente está activo

  @happy-path
  Scenario: Crear un cliente con todos los campos incluyendo los opcionales
    When creo un cliente con nombre "María" apellidos "Martínez Sánchez" email "maria.martinez@test.com" telefono "+34698765432" y fecha de nacimiento "1990-03-22"
    Then el código de respuesta es 201
    And la respuesta contiene un id generado
    And el campo "nombre" de la respuesta es "María"
    And el campo "telefono" de la respuesta es "+34698765432"
    And el campo "fechaNacimiento" de la respuesta es "1990-03-22"
    And el cliente está activo

  @error-path
  Scenario: Intentar crear un cliente sin email obligatorio
    When intento crear un cliente con nombre "Carlos" apellidos "Ruiz" y sin email
    Then el código de respuesta es 400
    And la respuesta es un error del cliente
    And el body de respuesta contiene "VALIDATION_ERROR"

  @error-path
  Scenario: Intentar crear un cliente con email con formato inválido
    When intento crear un cliente con email inválido "esto-no-es-un-email"
    Then el código de respuesta es 400
    And la respuesta es un error del cliente

  @error-path
  Scenario: Intentar crear un cliente con email duplicado
    Given existe un cliente con nombre "Pedro" apellidos "Sánchez" y email "pedro.duplicado@test.com"
    When creo un cliente con nombre "Pedro" apellidos "Sánchez" y email "pedro.duplicado@test.com"
    Then el código de respuesta es 409
    And el body de respuesta contiene "CONFLICT"
