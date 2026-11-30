# Selenium Automation Framework

Selenium and TestNG tests for the [TestArchitect Training demo store](https://demo.testarchitect.com/). Use Maven to run the tests and ExtentReports to view the results.

## Prerequisites

- JDK 21 and Maven on `PATH`.
- Chrome for local runs with the default settings.
- Access to the demo store. TC01-TC03 also need Mailinator for account activation.

## Run the tests

Run these commands from the repository root. The [default suite](src/test/resources/suites/testarchitecttraining.xml) runs TC01-TC05 on Chrome.

```sh
mvn test
```

Run one case by class and method.

```sh
mvn "-Dtest=testarchitecttraining.CartQuantityTest#TC09" test
```

Run TC01-TC10 by selecting the TestArchitect Training classes with `-Dtest`.

```sh
mvn "-Dtest=testarchitecttraining.*Test" test
```

In IntelliJ IDEA, import `pom.xml`, select JDK 21, and run the test method from the gutter.

## Test coverage

| ID | Test method | Scenario | Default suite |
| --- | --- | --- | --- |
| TC01 | `BuyItemTest.TC01` | Buy one item while signed in | Yes |
| TC02 | `BuyItemTest.TC02` | Buy multiple items | Yes |
| TC03 | `BuyItemTest.TC03` | Buy an item with direct bank transfer and cash on delivery | Yes |
| TC04 | `ProductSortTest.TC04` | Sort products by price in both directions | Yes |
| TC05 | `OrderHistoryTest.TC05` | Find two placed orders in order history and verify their dates and totals | Yes |
| TC06 | `BuyItemTest.TC06` | Place an order as a guest | No |
| TC07 | `CheckoutValidationTest.TC07` | Verify validation for blank required checkout fields | No |
| TC08 | `ClearCartTest.TC08` | Clear the shopping cart and verify the empty-cart page | No |
| TC09 | `CartQuantityTest.TC09` | Update item quantity and verify the displayed subtotal | No |
| TC10 | `ProductReviewTest.TC10` | Submit a product review and verify its content, rating, and count | No |

TC03 runs twice, once per payment method.

## Configuration and reports

Local Chrome runs with a visible window by default. Set `browser.headless=true` in [config.properties](src/test/resources/config.properties) for headless runs. For remote WebDriver, set `run.mode=remote` and `run.remote.url`. Set the `browser` parameter in the suite XML to choose the browser. Tests run directly default to Chrome.

Open `reports/run_<yyyyMMdd_HHmmss>/extent-report.html` after a run. Failure screenshots are stored in the same run directory under `screenshots/`. Maven Surefire also writes results under `target/surefire-reports/`.

## Repository layout

| Path | Purpose |
| --- | --- |
| `src/main/java/core/` | WebDriver lifecycle, element wrappers, logging, and reporting |
| `src/test/java/testcases/testarchitecttraining/` | TestArchitect Training test cases |
| `src/test/java/pageobjects/` | Store and email page objects |
| `src/test/java/assertions/` | Reusable assertions |
| `src/test/java/businessflow/` | Account and login flows |
| `src/test/java/common/` | Test data, constants, and utilities |
| `src/test/java/dataobjects/` | Test data models |
| `src/test/java/reference/automationexercise/` | Automation Exercise reference tests |
| `src/test/resources/suites/` | TestNG suite definitions |

## Known demo-site issues

- **TC08** - Items stayed in the cart after confirming **Clear shopping cart**. A diagnostic run captured HTTP 401 on the clear-cart request.
- **TC10** - The new review appeared with the correct comment and rating, but the review count stayed at 1.
- WordPress sometimes shows a critical error during account setup. Check the failure screenshot before rerunning.
