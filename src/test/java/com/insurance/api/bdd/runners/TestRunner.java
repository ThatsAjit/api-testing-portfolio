package com.insurance.api.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Cucumber entry point, executed by TestNG through Surefire.
 * Filter scenarios with -Dcucumber.filter.tags="@policies".
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.insurance.api.bdd.hooks", "com.insurance.api.bdd.steps"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = true)
public class TestRunner extends AbstractTestNGCucumberTests {

    /** Scenarios are independent; the stub resets its states before each one. */
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
