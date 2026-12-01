# API Testing Portfolio

[![API tests](https://github.com/ThatsAjit/api-testing-portfolio/actions/workflows/api-tests.yml/badge.svg)](https://github.com/ThatsAjit/api-testing-portfolio/actions/workflows/api-tests.yml)

All eight REST Assured + Java API automation frameworks of the portfolio in one repository, one per
business domain. Every framework is BDD (Gherkin features, a service class per API resource,
per-scenario context injection, JSON schema validation, the HTTP transcript attached to every
scenario). Domains with a public demo API run against it; the others ship an embedded WireMock
stub with scenario states and response templating, so the build is self-contained.

Each folder was merged from its own repository with `git subtree`, so the full commit history of
every framework is in this repository and each one still builds on its own from its folder. The
standalone repositories stay published and are linked below. The web UI frameworks live in
[web-testing-portfolio](https://github.com/ThatsAjit/web-testing-portfolio); the project gallery is at
[thatsajit.github.io](https://thatsajit.github.io).

| Domain | API under test | Folder | Standalone repo |
|---|---|---|---|
| E-commerce | DummyJSON (products, carts, JWT auth) | [rest-assured-java/ecommerce](rest-assured-java/ecommerce) | [ecommerce-restassured-java](https://github.com/ThatsAjit/ecommerce-restassured-java) |
| Banking | embedded WireMock stub | [rest-assured-java/banking](rest-assured-java/banking) | [banking-restassured-java](https://github.com/ThatsAjit/banking-restassured-java) |
| Healthcare | embedded WireMock stub | [rest-assured-java/health](rest-assured-java/health) | [health-restassured-java](https://github.com/ThatsAjit/health-restassured-java) |
| Logistics | embedded WireMock stub | [rest-assured-java/logistics](rest-assured-java/logistics) | [logistics-restassured-java](https://github.com/ThatsAjit/logistics-restassured-java) |
| Insurance | embedded WireMock stub | [rest-assured-java/insurance](rest-assured-java/insurance) | [insurance-restassured-java](https://github.com/ThatsAjit/insurance-restassured-java) |
| Enterprise / CRM | OrangeHRM demo REST API (session login) | [rest-assured-java/enterprise](rest-assured-java/enterprise) | [enterprise-restassured-java](https://github.com/ThatsAjit/enterprise-restassured-java) |
| Mobile services | embedded WireMock stub | [rest-assured-java/mobile](rest-assured-java/mobile) | [mobile-restassured-java](https://github.com/ThatsAjit/mobile-restassured-java) |
| Reservation systems | Restful Booker | [rest-assured-java/reservation](rest-assured-java/reservation) | [reservation-restassured-java](https://github.com/ThatsAjit/reservation-restassured-java) |

Each folder has its own README with the scenario list, settings and layout.

## Running one framework

JDK 17 and Maven 3.9:

```powershell
cd rest-assured-java/banking; mvn test
```

## Continuous integration

`.github/workflows/api-tests.yml` works out which framework folders a push or pull request touched and
runs only those (all of them on a manual run, or when the workflow itself changes), as a matrix of
one job per framework with the reports uploaded as artifacts. The `.github` folders inside the
framework folders are the workflows of the standalone repositories; GitHub only runs the root one.

## Keeping the folders in sync with the standalone repositories

Pull a framework's latest commits into its folder:

```powershell
git subtree pull --prefix=rest-assured-java/banking https://github.com/ThatsAjit/banking-restassured-java.git main
```

Push a change made here back to the standalone repository:

```powershell
git subtree push --prefix=rest-assured-java/banking https://github.com/ThatsAjit/banking-restassured-java.git main
```
