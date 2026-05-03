package com.shooter.runner;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Punto de entrada de la suite de Acceptance Tests de Shooter.
 * <p>
 * Ejecuta todos los ficheros .feature bajo src/test/resources/features.
 * <p>
 * Para ejecutar solo un subconjunto de escenarios usa la opción de tags:
 * <pre>
 *   mvn verify -Dcucumber.filter.tags="@smoke"
 *   mvn verify -Dcucumber.filter.tags="@clientes and not @error-path"
 * </pre>
 * <p>
 * El informe HTML + JSON de Cucumber se genera automáticamente en:
 *   target/cucumber-reports/
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty,"
              + "html:target/cucumber-reports/cucumber.html,"
              + "json:target/cucumber-reports/cucumber.json,"
              + "junit:target/cucumber-reports/cucumber.xml")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME,
        value = "com.shooter.steps,com.shooter.context,com.shooter.hooks,com.shooter.config.cucumber")
@ConfigurationParameter(key = FEATURES_PROPERTY_NAME,
        value = "src/test/resources/features")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME,
        value = "not @wip")
public class CucumberRunnerTest {
    // Esta clase es el punto de entrada. No necesita código adicional.
}
