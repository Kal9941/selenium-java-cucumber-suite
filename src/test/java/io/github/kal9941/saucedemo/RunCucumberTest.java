package io.github.kal9941.saucedemo;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point of the Cucumber suite on the JUnit Platform. Plugins, parallelism and reports are
 * configured in {@code src/test/resources/junit-platform.properties}; tag selection comes from
 * {@code -Dcucumber.filter.tags} (set by the {@code api} / {@code ui} Maven profiles).
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "io.github.kal9941.saucedemo.steps,io.github.kal9941.saucedemo.hooks")
public class RunCucumberTest {
}
