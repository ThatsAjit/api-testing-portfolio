package com.shop.api.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Cucumber entry point, executed by TestNG through Surefire.
 * Filter scenarios with -Dcucumber.filter.tags="@products".
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.shop.api.bdd.hooks", "com.shop.api.bdd.steps"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = true)
public class TestRunner extends AbstractTestNGCucumberTests {

    /** Scenarios are independent (DummyJSON never persists writes), so they can run in parallel. */
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
