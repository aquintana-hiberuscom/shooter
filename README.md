# Shooter — Acceptance Test Framework

Framework de acceptance tests para verificar APIs REST usando OpenAPI + Cucumber + Spring Boot.

## ¿Para qué sirve?

Shooter permite testear cualquier aplicación a través de los endpoints que expone.
A partir de un `openapi.yaml`, genera clientes REST con Feign y ejecuta los escenarios
definidos en ficheros `.feature` de Cucumber contra la aplicación bajo prueba.

**Caso de uso principal**: verificar que una aplicación sigue funcionando correctamente
después de ser migrada a otra tecnología.

## Stack

- Java 17 + Spring Boot 3.2
- OpenAPI Generator → FeignClient (`spring-cloud`)
- Cucumber 7 + JUnit Platform
- Informe HTML + JSON en `target/cucumber-reports/`

## Estructura

```
src/
├── main/
│   ├── java/com/shooter/
│   │   ├── ShooterApplication.java
│   │   ├── client/ClientesFeignClient.java   ← @FeignClient generado
│   │   └── config/                           ← Feign, Jackson, excepciones
│   └── resources/
│       ├── api/openapi.yaml                  ← API de la aplicación bajo prueba
│       └── application.yml
└── test/
    ├── java/com/shooter/
    │   ├── context/ScenarioContext.java       ← Estado compartido entre steps
    │   ├── hooks/ShooterHooks.java            ← Registro y resumen de llamadas
    │   ├── runner/CucumberRunnerTest.java     ← Suite entry point
    │   └── steps/                            ← Step Definitions por endpoint
    └── resources/
        └── features/                         ← Escenarios .feature
```

## Uso rápido

### 1. Apunta a tu aplicación

Edita `src/test/resources/application-test.yml`:
```yaml
shooter:
  target:
    base-url: http://tu-aplicacion:8080
```

O usa variable de entorno:
```bash
export SHOOTER_TARGET_BASE_URL=http://tu-aplicacion:8080
```

### 2. Proporciona tu openapi.yaml

Sustituye `src/main/resources/api/openapi.yaml` por el de la aplicación que quieres testear.

### 3. Ejecuta los tests

```bash
# Todos los acceptance tests
mvn verify

# Solo los marcados como @smoke
mvn verify -Dcucumber.filter.tags="@smoke"

# Contra un servidor específico
SHOOTER_TARGET_BASE_URL=http://staging:8080 mvn verify
```

### 4. Consulta el informe

```
target/cucumber-reports/cucumber.html
```

## Añadir nuevos escenarios

Crea o edita ficheros `.feature` en `src/test/resources/features/`.
Los steps disponibles son:

### When — Llamadas REST
```gherkin
When creo un cliente con nombre "Juan" apellidos "García" y email "juan@test.com"
When modifico el teléfono del cliente al "+34699999999"
When doy de baja al cliente con motivo "Solicitud del cliente"
```

### Then — Verificaciones
```gherkin
Then el código de respuesta es 201
Then la respuesta es exitosa
Then el campo "nombre" de la respuesta es "Juan"
Then el campo "estado" de la respuesta es "ACTIVO"
Then el body de respuesta contiene "VALIDATION_ERROR"
Then la respuesta contiene un id generado
```
