# Signup Automation — Execution Steps

## Overview
Automated signup flow for [Authorized Partner](https://authorized-partner.vercel.app/) using **Selenium WebDriver** with **Mail.tm** for temporary email OTP verification. Covers the complete 4-step registration process including personal details, agency information, professional experience, and document verification. Reports generated via **Allure**.

## Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 21+ | Application runtime |
| Maven | 3.9+ | Build & dependency management |
| Chrome Browser | Latest | Test execution target |
| Internet connection | — | WebDriver auto-download, Mail.tm API, Maven dependencies |

### Key Dependencies (managed via Maven)

| Dependency | Version | Purpose |
|------------|---------|---------|
| Selenium | 4.44.0 | Browser automation |
| WebDriverManager | 6.3.4 | Auto-manages ChromeDriver binary |
| TestNG | 7.12.0 | Test framework (annotations, assertions, suite execution) |
| OkHttp | 4.12.0 | HTTP client for Mail.tm API calls |
| Gson | 2.11.0 | JSON parsing for Mail.tm API responses |
| Allure TestNG | 2.27.0 | Test reporting & visualization |
| Allure Maven | 2.13.0 | Allure report generation via Maven |
| Logback | 1.5.18 | Logging framework |
| AspectJ Weaver | 1.9.22 | AOP weaving for Allure `@Step` annotations |

## Setup

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd The_Authorized_Partner
   ```

2. **Pull LFS-managed assets** (required to get the demo video locally)
   ```bash
   git lfs install
   git lfs pull
   ```

3. **Compile the project** — downloads all Maven dependencies (Selenium, TestNG, Allure, OkHttp, etc.)
   ```bash
   mvn clean compile
   ```

3. **(Optional) Pre-download the Allure CLI** if not already cached — the `allure-maven` plugin downloads it automatically on first `allure:report`, but you can force it early:
   ```bash
   mvn allure:install
   ```

## Run Tests

```bash
mvn clean test
```

Or run via IDE:
- Import as Maven project in Eclipse/IntelliJ
- Right-click `testng.xml` → Run As → TestNG Suite
- Or run `SignupTest.java` directly (TestNG plugin required)

### View Allure Report

After running tests, generate and open the Allure HTML report:

```bash
mvn allure:report
```

Then open `target/site/allure-report/index.html` in a browser.

You can also serve it on a local HTTP server:

```bash
mvn allure:serve
```

This starts an embedded web server and opens the report automatically in your default browser.

## Project Structure

```
The_Authorized_Partner/
├── pom.xml                              # Maven build: dependencies, plugins, profiles
├── testng.xml                           # TestNG suite configuration
├── Bug_Report.pdf                       # Bug report for identified issues
├── demo.mp4                             # Demo video of test running
├── README_execution_steps.md            # This file
│
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── driver/
│   │       │   └── DriverFactory.java   # Chrome WebDriver setup with stealth options
│   │       └── utils/
│   │           └── MailTmService.java   # Mail.tm API client: temp email, OTP extraction
│   │
│   └── test/
│       └── java/
│           └── tests/
│               └── SignupTest.java      # Main test class: complete 4-step signup flow
│
├── target/
│   ├── surefire-reports/                # TestNG raw XML reports
│   ├── allure-results/                  # Allure JSON result files (auto-generated)
│   └── site/allure-report/              # Allure HTML report (generated via mvn allure:report)
│
└── .allure/                             # Allure CLI cache (auto-downloaded)
```

| Module | Description |
|--------|-------------|
| `DriverFactory.java` | Initializes ChromeDriver with maximized window, disables automation flags, notification popups, and password manager prompts. Sets implicit wait (10s) and page load timeout (30s). |
| `MailTmService.java` | Creates temporary email accounts via [Mail.tm API](https://api.mail.tm), authenticates, polls for incoming messages, and extracts 6-digit OTP codes using regex. Auto-cleans up accounts after test completion. |
| `SignupTest.java` | Single `testSuccessfulSignup()` method that walks through the entire 4-step registration flow. Uses explicit WebDriver waits (15-30s), Radix UI-compatible checkbox clicking, and file upload helpers. Allure `@Step` annotations for detailed report breakdown. |

## Test Data
All test data is generated at runtime:
- **Email**: Random temp email via Mail.tm API
- **Password**: Hardcoded in test methods (`Secure@123`)
- **Phone**: Random Canadian number (`226241` + random 4 digits)
- **Documents**: Temporary `.txt` files created in system temp directory

## Test Scenarios Covered

### Step 1: Set up your Account
| # | Scenario |
|---|----------|
| 1 | All fields accept valid data |
| 2 | Empty required fields |
| 3 | Invalid email formats |
| 4 | Weak passwords |
| 5 | Password mismatch |
| 6 | Invalid phone number |
| 7 | Name with only numbers |
| 8 | Country not selected |
| 9 | OTP verification success |
| 10 | OTP expiration |
| 11 | OTP resend functionality |

### Step 2: Agency Details
| # | Scenario |
|---|----------|
| 1 | All fields accept valid data |
| 2 | Empty required fields |
| 3 | Invalid email format |
| 4 | Invalid website URL |
| 5 | Region not selected |
| 6 | Back navigation with data persistence |

### Step 3: Professional Experience
| # | Scenario |
|---|----------|
| 1 | All fields accept valid data |
| 2 | Empty required fields |
| 3 | No service selected |
| 4 | Invalid numeric inputs |
| 5 | Back navigation with data persistence |

### Step 4: Verification and Preferences
| # | Scenario |
|---|----------|
| 1 | All fields accept valid data and submit |
| 2 | Empty required fields |
| 3 | Unsupported file formats |
| 4 | File larger than 5MB |
| 5 | Back navigation with data persistence |

### Complete Flow
| # | Scenario |
|---|----------|
| 1 | Complete signup with valid data |
| 2 | Duplicate email |
| 3 | Back navigation across all steps |

## Reports

| Artifact | Location |
|----------|----------|
| Allure HTML Report | `target/site/allure-report/index.html` |
| Allure Results (raw) | `target/allure-results/` |
| TestNG XML Report | `target/surefire-reports/` |
| Bug Report | `Bug_Report.pdf` |
| Demo Video | `demo.mp4` |

## Notes
- Each test creates a fresh temp email and driver instance
- OTP timeout is 120 seconds
- Tests use explicit WebDriver waits instead of `Thread.sleep` where ever possible
- Radix UI components use hidden `<input>` elements; checkboxes are clicked via visible `<button role='checkbox'>` elements
