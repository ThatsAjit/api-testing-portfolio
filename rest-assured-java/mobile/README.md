# Mobile Services API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for a mobile operator REST API:
subscriber lookup, the plan catalogue, top-ups that change the balance, plan changes, SIM activation
(once only), monthly usage against the plan allowance, validation, not-found and unauthorised paths.

There is no public demo telecom API, so the API contract is implemented as a **WireMock stub** that
ships inside the repository (`src/test/resources/wiremock/mappings`). The stub starts on a random
port at the beginning of the test run and the suite runs against it, which makes the build
self-contained and deterministic on CI. Point `base.url` at a real deployment to run the same
scenarios against it. The stub uses WireMock scenario states (balance after a top-up, SIM already
active) and response templating to echo request values and compute the new balance.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service
class (the API equivalent of a page object) and share a per-scenario `ScenarioContext` through
PicoContainer. Every scenario's HTTP transcript is attached to the Cucumber report.

Matching UI frameworks for the mobile domain: `mobile-selenium-java` and `mobile-playwright-dotnet`.

## Features and scenarios (13)

| Feature (tag) | Scenario |
|---|---|
| subscribers-plans (`@subscribers @plans`) | A subscriber can be fetched by number |
| subscribers-plans | An unknown number returns 404 |
| subscribers-plans | A malformed number is rejected |
| subscribers-plans | The plan catalogue is listed |
| subscribers-plans | A plan can be fetched by code |
| subscribers-plans | An unknown plan returns 404 |
| subscribers-plans | Monthly usage stays within the plan allowance |
| subscribers-plans | Calls without an API key are rejected |
| topups-sims (`@topups @sims`) | A top-up increases the balance |
| topups-sims | A top-up of zero is rejected |
| topups-sims | A plan change is scheduled for the next day |
| topups-sims | Changing to an unknown plan fails |
| topups-sims | A new SIM is activated once |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@topups"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `embedded` (start the WireMock stub); any `https://...` targets a deployment |
| API key | `-Dapi.key` / `API_KEY` | `portfolio-demo-key` (what the stub expects in `X-Api-Key`) |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/telco/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification (base URL, JSON, API key, log filter)
  client/TrafficLogFilter.java    records requests and responses for the report
  services/TelcoService.java      subscribers, plans, top-ups, SIM activation, usage
src/test/java/com/telco/api/bdd/
  hooks/Hooks.java                WireMock lifecycle, state reset, transcript attachment
  steps/                          CommonSteps, TelcoSteps
  support/ScenarioContext.java    per-scenario state (service, last response, remembered values)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       subscribers-plans, topups-sims
  schemas/                        subscriber, topup, error
  wiremock/mappings/              the API stub (subscribers-plans, topups-sims, unauthorized)
  config.properties
```
