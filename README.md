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
| `src/test/java/testcases/finalexam/` | Final exam test cases |
| `src/test/java/pageobjects/` | Store and email page objects |
| `src/test/java/assertions/` | Reusable assertions |
| `src/test/java/businessflow/` | Account and login flows |
| `src/test/java/common/` | Test data, constants, and utilities |
| `src/test/java/dataobjects/` | Test data models |
| `src/test/java/reference/automationexercise/` | Automation Exercise reference tests |
| `src/test/resources/suites/` | TestNG suite definitions, including `final-exam.xml` for the final exam |

## Known demo-site issues

- **TC08** - Items stayed in the cart after confirming **Clear shopping cart**. A diagnostic run captured HTTP 401 on the clear-cart request.
- **TC10** - The new review appeared with the correct comment and rating, but the review count stayed at 1.
- WordPress sometimes shows a critical error during account setup. Check the failure screenshot before rerunning.

<!-- Claude-AI: final exam section -->
## Final exam

The final exam reuses this framework. The exercise code stays as it is. Final exam work goes in its own package, suite, and branches so the two never get mixed up.

| Item | Exercise | Final exam |
| --- | --- | --- |
| Test classes | `src/test/java/testcases/testarchitecttraining/` | `src/test/java/testcases/finalexam/` |
| Class name | `BuyItemTest` | `FinalBuyItemTest` (starts with `Final`) |
| Test description | `TC_01 - ...` | `[FINAL] TC_01 - ...` |
| Suite | `suites/testarchitecttraining.xml` | `suites/final-exam.xml` |
| Branch | `feature/...` | `final/...` |

Page objects, flows, assertions, and test data are shared. If a final test needs a new or changed page method, add it to the shared code. Do not copy page objects into `finalexam`.

### Add a final test case

1. Create or open a `Final<Feature>Test` class in `testcases/finalexam` that extends `TestBase`.
2. Start the `@Test` description with `[FINAL]`. The ExtentReport uses the description as the test name, so exam tests are easy to spot.
3. Add the class and method to [final-exam.xml](src/test/resources/suites/final-exam.xml).
4. Add a row to the coverage table below.

`FinalBuyItemTest.TC01` is a sample that follows the same flow as exercise TC01. Replace or remove it when the real exam cases are ready.

### Run the final exam

Run the whole final exam suite.

```sh
mvn "-DsuiteXmlFile=src/test/resources/suites/final-exam.xml" test
```

Run one final test case.

```sh
mvn "-Dtest=finalexam.FinalRegisteredUserOrderTest#Q1" test
```

In IntelliJ IDEA, right-click `final-exam.xml` and choose **Run**.

### Final exam coverage

| ID | Test method | Scenario |
| --- | --- | --- |
| FINAL Q1 | `FinalRegisteredUserOrderTest.Q1` | Exam: a new user buys a random item with a random payment method and finds the order in order history |
| FINAL Q2 | `FinalGuestCheckoutTest.Q2` | Exam: a guest buys 2 items, gets errors for blank mandatory fields, then completes the order |
| FINAL TC01 | `FinalBuyItemTest.TC01` | Sample: buy one item while signed in (same flow as exercise TC01) |
| FINAL TC11 | `FinalLoginTest.TC11` | Mock: error messages for blank username, blank password, and wrong password |
| FINAL TC12 | `FinalSearchTest.TC12` | Mock: search by keyword, then search a keyword with no results |
| FINAL TC13 | `FinalAddressTest.TC13` | Mock: save a billing address in My Account and check that checkout fills it in |
| FINAL TC14 | `FinalProductDetailTest.TC14` | Mock: add quantity 2 from the product detail page and check the mini cart |
| FINAL TC15 | `FinalSaleProductTest.TC15` | Mock: every product with the Sale badge has a sale price lower than the old price |

TC11-TC15 are mock exam cases for practice, sized for a 4-hour exam without AI help.

Demo-site notes found while preparing the mock exam:

- **Wishlist** and **Quick View** do not work. Their AJAX requests return HTTP 401, the same issue as TC08, and Quick View shows "Error with ajax".
- The **Offers** menu opens the Electronic Components & Supplies category. It is not a page with only sale products.
- The search page sometimes returns a WordPress critical error (HTTP 500). Rerun before you debug the test.

### Submit the source code

The exam is submitted as files, not as a Git link. Commit your work on the final branch, then export the committed source as a zip from the repository root.

```sh
git archive --format=zip -o Selenium_Level2_FinalExam.zip HEAD
```

The zip only has committed files, so `target/`, `reports/`, and IDE files are left out. Uncommitted changes are not included, so run `git status` first. If the trainer also wants the test results, attach the latest `reports/run_<yyyyMMdd_HHmmss>/` folder separately.
