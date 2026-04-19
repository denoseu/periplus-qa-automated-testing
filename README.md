# Periplus QA — Automated Testing

Technical-test submission for the QA Internship.
**Scenario:** Option B — Periplus Shopping Cart.

Stack: **Java 17 + Maven + Selenium 4 + TestNG + WebDriverManager**, using the **Page Object Model**.

> **Heads up:** this repo does **not** ship with a working Periplus account. You need to register your own at https://www.periplus.com/ and put the credentials in `src/test/resources/config.properties` before running the test — see the [Configuration](#configuration) section below.

---

## What's inside

| File | Purpose |
|------|---------|
| `pom.xml` | Maven build + dependencies. |
| `testng.xml` | TestNG suite definition. |
| `src/test/java/PeriplusCartTest.java` | Automated test (Q2.2). |
| `src/test/java/pages/LoginPage.java` | Login page object. |
| `src/test/java/pages/ProductPage.java` | Product search / detail page object. |
| `src/test/java/pages/CartPage.java` | Cart page object (verification helpers). |
| `src/test/java/utils/ConfigReader.java` | Reads `config.properties`. |
| `src/test/resources/config.properties` | Test data (credentials, product, qty). |

---

## Prerequisites

- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **Google Chrome** (latest stable)
- **Your own Periplus account** — register one at https://www.periplus.com/ before running the test.

ChromeDriver is resolved automatically by **WebDriverManager** — no manual download needed.

---

## Configuration

> **Before you run the test, create a Periplus account of your own** at https://www.periplus.com/ and plug your credentials into the config file below.

Credentials and test data live in `src/test/resources/config.properties`:

```properties
baseUrl=https://www.periplus.com/
email=your-email@example.com
password=your-password
productName=Atomic Habits
expectedQty=1
```

| Key | What to put here |
|-----|------------------|
| `email` | The email you used to register on Periplus. |
| `password` | The password for that account. |
| `productName` | Any product you want to search for (e.g. `Atomic Habits`, `The Alchemist`). |
| `expectedQty` | Expected cart quantity after one "Add to Cart" click — leave as `1`. |

**Do not commit your real credentials.** If you fork this repo, either keep `config.properties` local only, or move credentials to environment variables before pushing.

---

## Run the test

### From the command line

```bash
mvn clean test
```

### From IntelliJ IDEA / Eclipse

1. Import the project as a **Maven** project.
2. Right-click `src/test/java/PeriplusCartTest.java` → **Run 'PeriplusCartTest'**.

---

## What the automated test does

1. Opens Google Chrome in a new window.
2. Navigates to `https://www.periplus.com/`.
3. Logs in with the test account.
4. Searches for a product (`Atomic Habits` by default).
5. Opens the first matching product and captures its name + price.
6. Clicks **Add to Cart**.
7. Navigates to the cart page.
8. Asserts:
   - the product is present in the cart,
   - the quantity equals `expectedQty` (default `1`),
   - the price on the cart row matches the price from the product page.

Every meaningful step is logged via `java.util.logging` so the run output tells you exactly what happened.

---

## Troubleshooting

| Symptom | Likely cause / fix |
|---------|-------------------|
| `config.properties not found in classpath` | Make sure it lives in `src/test/resources/`. |
| Chrome closes immediately / version mismatch | Update Chrome; WebDriverManager will fetch the matching driver on next run. |
| Login fails | Double-check credentials in `config.properties` and that the account is not locked. |
| Selectors no longer match | Periplus may have updated its DOM — adjust the locators in the `pages/` classes. |

---

## Notes on design decisions

- **Page Object Model**: each page (Login / Product / Cart) owns its own locators and actions, so the test class reads like a scenario, not a pile of selectors.
- **`ConfigReader`** keeps credentials and test data out of the test code — swap environments by editing one file.
- **Explicit `WebDriverWait`** (15 s) instead of `Thread.sleep` — the test is resilient to page-load jitter.
- **`@BeforeMethod` / `@AfterMethod`** give every test a fresh browser; nothing leaks between tests.
- **`testng.xml`** makes it easy to expand the suite with more cases without touching the Maven config.