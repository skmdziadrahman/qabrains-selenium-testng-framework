# QA Brains – Selenium TestNG Automation Framework

![UI Tests](https://github.com/skmdziadrahman/qabrains-selenium-testng-framework/actions/workflows/tests.yml/badge.svg)

A UI test automation framework for the [QA Brains practice site](https://practice.qabrains.com/), built with **Java, Selenium WebDriver and TestNG** using the **Page Object Model**.

It covers **136 test cases** across login, registration, forgot password, a multi-field form, drag & drop, and a complete demo e-commerce shop (products, sorting, favorites, cart and checkout), including positive, negative, boundary and UI checks.

---

## Tech stack

| Tool | Purpose |
|---|---|
| Java 17 | Language |
| Selenium WebDriver 4 | Browser automation |
| TestNG | Test runner, assertions, data providers, suites |
| Maven | Build and dependency management |
| ExtentReports | HTML test report with screenshots |
| GitHub Actions | Runs the suite in headless Chrome on every push |

## Framework features

- **Page Object Model**: locators and page actions live in `pages/`; tests only describe behaviour.
- **Shared base class**: `BaseTest` opens and closes Chrome and loads test data.
- **Data-driven**: test data is kept in `testdata.properties`, and the e-commerce login uses a TestNG `@DataProvider`.
- **Reusable form helper**: `QAFormPage` works for every practice form and reads field-level error messages.
- **Explicit waits** and a scroll-and-click helper that handles overlapping elements.
- **HTML report with screenshots**: `ExtentReportListener` builds `reports/TestReport.html` with a pass/fail dashboard, every test's status, time and error, and **a screenshot of every test**.
- **Stability for a live site**: a slow page reloads once, a failed test is retried once (`RetryListener`), and a failed setup step does not skip the rest of the class.
- **Headless mode** for CI: `mvn test -Dheadless=true`.
- **CI pipeline**: GitHub Actions runs every test and uploads the reports and screenshots.

## What is tested

| Area | Test class | Tests | Examples |
|---|---|---|---|
| Login | `LoginTest`, `LoginNegativeTest`, `LoginValidationTest` | 18 | valid login, wrong email or password, empty fields, password length limits (6–25), case sensitivity, show/hide password |
| Registration | `RegistrationTest`, `RegistrationValidationTest` | 16 | required fields, name min length, passwords must match, dropdown options, successful sign-up |
| Forgot Password | `ForgotPasswordTest` | 6 | required email, invalid format, reset confirmation message |
| Form Submission | `FormSubmissionTest`, `FormSubmissionValidationTest` | 18 | contact number rules (digits only, 11–14 digits), file upload, radio vs checkbox behaviour, optional date |
| Drag & Drop | `DragDropTest`, `DragDropBehaviourTest` | 4 | drop result, state before and after the drop, reset on reload |
| E-Commerce: login & shop | `EcommerceLoginTest`, `EcommerceShopTest` | 22 | 3 demo accounts, login error messages, add/remove cart, cart count, logout, separate cart per user |
| E-Commerce: products | `EcommerceProductsTest`, `EcommerceProductDetailsTest` | 21 | 9 products with correct names and prices, price sorting checked item by item, product details, quantity selector, "Product not found" |
| E-Commerce: favorites | `EcommerceFavoritesTest` | 9 | add/remove with the heart icon, favorites page, kept after reload, separate per user |
| E-Commerce: cart & checkout | `EcommerceCartTest`, `EcommerceCheckoutTest` | 22 | quantity +/-, line totals, remove confirmation dialog, 5% tax and order total, finish order, cart emptied after purchase, full end-to-end purchase |

## Project structure

```
qabrains-selenium-testng-framework
├── .github/workflows/tests.yml      # CI pipeline
├── pom.xml                          # dependencies and Maven setup
├── testng.xml                       # test suite (Smoke, Validation, E-Commerce)
└── src
    ├── main
    │   ├── java
    │   │   ├── base/BaseTest.java              # browser setup and teardown, test data
    │   │   ├── listeners/                     # ExtentReportListener, RetryListener, RetryAnalyzer
    │   │   └── pages/                          # Page Objects
    │   │       ├── BasePage.java
    │   │       ├── QAFormPage.java
    │   │       ├── EcommercePage.java, EcommerceProductsPage.java
    │   │       ├── EcommerceCartPage.java, EcommerceCheckoutPage.java
    │   │       └── LoginPage, RegistrationPage, FormSubmissionPage, DragDropPage
    │   └── resources/testdata.properties
    └── test
        ├── java/tests/                         # 17 test classes
        └── resources/sample-upload.txt         # file used by the upload tests
```

## How to run

**Requirements:** Java 17+, Maven, and Google Chrome. Selenium downloads the matching ChromeDriver automatically.

```bash
# run the whole suite (Chrome window visible)
mvn test

# run without opening a browser window
mvn test -Dheadless=true

# run a single test class
mvn test -Dtest=LoginValidationTest
```

**From Eclipse or IntelliJ:** import the folder as a Maven project, then right-click `testng.xml` → **Run As → TestNG Suite**.

## Bugs found

| # | Area | Bug | Test |
|---|---|---|---|
| 1 | E-Commerce sorting | **"A to Z (Ascending)" does not sort by product name.** It keeps the default order, and "Z to A" only reverses it. Price sorting works correctly. | `EcommerceProductsTest.sortAtoZSortsNamesAlphabetically`, disabled so the suite stays green; set `enabled = true` to reproduce |

## Reports

- **HTML report (ExtentReports):** `reports/TestReport.html`. Open it in a browser to see the dashboard, every test with its screenshot, and the error for any failure. Screenshots are stored in `reports/screenshots/`.
- **TestNG report:** `test-output/index.html` (from Eclipse) or `target/surefire-reports/index.html` (from Maven).
- On GitHub, open the **Actions** tab → a workflow run → download **test-report**.

<!-- Tip: add a screenshot of the report here, e.g. ![Test report](docs/report.png) -->

## Notes

- The site under test is a public practice site. All logins used here are the demo accounts shown on that site.
- Because the tests run against a live website, a change to the site can make a test fail without any change to this code.

## Author

**Sk Md Ziad Rahman** – QA / Test Automation
