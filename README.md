# Authorized Partner — Signup Automation

![Java](https://img.shields.io/badge/Java-21-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.44.0-green)
![TestNG](https://img.shields.io/badge/TestNG-7.12.0-red)
![Maven](https://img.shields.io/badge/Maven-3.9%2B-blue)
![Allure](https://img.shields.io/badge/Allure-2.27.0-purple)

Automated end-to-end testing of the **Authorized Partner registration workflow** using **Selenium WebDriver, Java, TestNG, Mail.tm API, and Allure Reports**.

The project was created as a QA automation exercise with a focus on testing the complete signup journey, handling real-world OTP verification, validating edge cases, and producing actionable test results.

---

## 📌 Overview

The application provides a multi-step registration process for becoming an Authorized Partner.

The automation covers the complete workflow:

```text
Account Setup
      ↓
Email OTP Verification
      ↓
Agency Details
      ↓
Professional Experience
      ↓
Document Verification & Preferences
      ↓
Final Submission
```

Instead of using a static email address, the framework creates a **temporary email account through the Mail.tm API**, waits for the OTP, extracts the verification code, and uses it during the signup flow.

This allows the test to exercise the actual email verification workflow rather than bypassing it.

---

## 🎯 Testing Objectives

The main objectives of this automation project are to:

* Automate the complete signup workflow
* Validate positive and negative scenarios
* Test required-field validations
* Verify email OTP functionality
* Test navigation between registration steps
* Verify data persistence during back navigation
* Validate document upload restrictions
* Test duplicate registration behavior
* Handle dynamically generated test data
* Generate detailed execution reports
* Identify and document application defects

---

## 🧪 Test Coverage

### Step 1 — Account Setup

| #  | Scenario                         |
| -- | -------------------------------- |
| 1  | Submit valid account information |
| 2  | Required field validation        |
| 3  | Invalid email format             |
| 4  | Weak password                    |
| 5  | Password confirmation mismatch   |
| 6  | Invalid phone number             |
| 7  | Name containing only numbers     |
| 8  | Country not selected             |
| 9  | Successful OTP verification      |
| 10 | OTP expiration                   |
| 11 | OTP resend functionality         |

### Step 2 — Agency Details

| # | Scenario                              |
| - | ------------------------------------- |
| 1 | Submit valid agency information       |
| 2 | Required field validation             |
| 3 | Invalid email format                  |
| 4 | Invalid website URL                   |
| 5 | Region not selected                   |
| 6 | Back navigation with data persistence |

### Step 3 — Professional Experience

| # | Scenario                              |
| - | ------------------------------------- |
| 1 | Submit valid professional information |
| 2 | Required field validation             |
| 3 | No service selected                   |
| 4 | Invalid numeric input                 |
| 5 | Back navigation with data persistence |

### Step 4 — Verification & Preferences

| # | Scenario                              |
| - | ------------------------------------- |
| 1 | Submit valid verification information |
| 2 | Required field validation             |
| 3 | Unsupported file format               |
| 4 | File larger than 5 MB                 |
| 5 | Back navigation with data persistence |

### End-to-End Scenarios

| # | Scenario                                              |
| - | ----------------------------------------------------- |
| 1 | Complete signup using valid information               |
| 2 | Registration using an existing email                  |
| 3 | Navigate backward through multiple registration steps |

---

## 🏗️ Automation Architecture

The project follows a lightweight separation of responsibilities between driver management, external service integration, and test execution.

```text
                    ┌──────────────────────┐
                    │     SignupTest       │
                    │   TestNG Test Class  │
                    └──────────┬───────────┘
                               │
                 ┌─────────────┴─────────────┐
                 │                           │
                 ▼                           ▼
       ┌─────────────────┐        ┌──────────────────┐
       │ DriverFactory   │        │ MailTmService    │
       │                 │        │                  │
       │ ChromeDriver    │        │ Temporary Email  │
       │ Configuration   │        │ OTP Retrieval    │
       └────────┬────────┘        └────────┬─────────┘
                │                          │
                ▼                          ▼
       ┌─────────────────┐        ┌──────────────────┐
       │ Selenium        │        │ Mail.tm API      │
       │ Web Automation  │        │                  │
       └─────────────────┘        └──────────────────┘

                        │
                        ▼
                ┌───────────────┐
                │ Allure Report │
                └───────────────┘
```

### Main Components

#### `DriverFactory.java`

Responsible for:

* Initializing ChromeDriver
* Configuring browser options
* Maximizing the browser window
* Disabling unnecessary browser notifications/prompts
* Configuring page-load timeout
* Configuring implicit wait
* Providing the WebDriver instance

#### `MailTmService.java`

Responsible for:

* Creating temporary email accounts
* Authenticating with Mail.tm
* Polling for incoming messages
* Extracting the OTP from email content
* Returning the OTP to the test
* Cleaning up temporary accounts

#### `SignupTest.java`

Contains the main end-to-end signup automation.

The test:

1. Opens the application
2. Generates test data
3. Creates a temporary email
4. Completes account registration
5. Retrieves the OTP through Mail.tm
6. Verifies the email
7. Completes agency details
8. Completes professional experience
9. Uploads verification documents
10. Completes the final submission

#### `testng.xml`

Defines the TestNG suite and executes:

```text
tests.SignupTest
```

---

## 🛠️ Technology Stack

| Technology         | Version | Purpose                       |
| ------------------ | ------: | ----------------------------- |
| Java               |      21 | Programming language          |
| Selenium WebDriver |  4.44.0 | Browser automation            |
| TestNG             |  7.12.0 | Test execution & assertions   |
| Maven              |    3.9+ | Build & dependency management |
| WebDriverManager   |   6.3.4 | ChromeDriver management       |
| OkHttp             |  4.12.0 | Mail.tm API communication     |
| Gson               |  2.11.0 | JSON parsing                  |
| Allure TestNG      |  2.27.0 | Test reporting                |
| Allure Maven       |  2.13.0 | Report generation             |
| AspectJ Weaver     |  1.9.22 | Allure step instrumentation   |

The dependency versions are defined in `pom.xml`.

---

## 📂 Project Structure

```text
TheAuthorizePartner-VRIT/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── driver/
│   │       │   └── DriverFactory.java
│   │       │
│   │       └── utils/
│   │           └── MailTmService.java
│   │
│   └── test/
│       └── java/
│           └── tests/
│               └── SignupTest.java
│
├── pom.xml
├── testng.xml
├── Bug_Report.pdf
├── demo.mp4
├── README_execution_steps.md
├── .gitignore
└── .gitattributes
```

The repository currently contains the automation source, TestNG configuration, bug report, demo video, and execution documentation.

---

## ⚙️ Prerequisites

Make sure the following are installed:

* Java 21+
* Maven 3.9+
* Google Chrome
* Git
* Git LFS
* Internet connection

Internet access is required because the framework communicates with the Mail.tm API and Maven may need to download dependencies.

---

## 🚀 Installation

### 1. Clone the repository

```bash
git clone https://github.com/SauravManandhar023/TheAuthorizePartner-VRIT.git
```

Navigate into the project:

```bash
cd TheAuthorizePartner-VRIT
```

### 2. Initialize Git LFS

The repository contains a demo video managed through Git LFS.

```bash
git lfs install
git lfs pull
```

### 3. Compile the project

```bash
mvn clean compile
```

Maven will download the required dependencies automatically.

---

## ▶️ Running the Tests

Run the complete TestNG suite:

```bash
mvn clean test
```

The configured TestNG suite executes `SignupTest`.

### Run from an IDE

The project can also be opened as a Maven project in:

* IntelliJ IDEA
* Eclipse

Then run:

```text
testng.xml
```

as a TestNG suite.

---

## 📊 Allure Reporting

After test execution, generate the Allure report:

```bash
mvn allure:report
```

The generated report can be found at:

```text
target/site/allure-report/index.html
```

Alternatively:

```bash
mvn allure:serve
```

This generates and opens the report through a local web server.

The framework uses Allure `@Step` annotations to provide a detailed breakdown of the automated workflow.

---

## 🔄 Test Data Strategy

The automation avoids relying entirely on static test data.

### Email

A temporary email account is generated through the Mail.tm API.

```text
Test → Mail.tm API → Temporary Email
                    ↓
                OTP Email
                    ↓
              OTP Extraction
                    ↓
                Signup Test
```

### Phone Number

A random Canadian phone number is generated at runtime.

### Documents

Temporary document files are generated in the system temporary directory for upload testing.

### Password

The current exercise uses a predefined password for the automated flow.

> For a production framework, credentials and other sensitive test data should be externalized through environment variables or a secrets manager rather than being stored directly in the test code.

---

## ⏱️ Synchronization Strategy

The automation uses Selenium explicit waits for elements that require synchronization with the application.

Examples of conditions handled include:

* Element visibility
* Element clickability
* Page transitions
* OTP availability
* Dynamic UI components

`Thread.sleep()` is avoided wherever possible.

The OTP polling mechanism has a timeout of approximately **120 seconds**.

This approach makes the automation less dependent on fixed delays and more responsive to the actual application state.

---

## 🧩 Handling Dynamic UI Components

The application uses Radix UI components that can contain hidden native inputs.

For checkbox interactions, the automation targets the visible:

```html
<button role="checkbox">
```

rather than attempting to interact directly with the hidden input.

This was necessary to make the automation interact with the component in the same way a real user would.

---

## 🐛 Defect Investigation

The project includes a dedicated bug report:

```text
Bug_Report.pdf
```

The purpose of including the bug report is to demonstrate that the exercise was not limited to writing automation scripts.

The testing process also involved:

1. Exploring the application
2. Identifying unexpected behavior
3. Reproducing the issue
4. Determining the affected workflow
5. Documenting the observed behavior
6. Recording the defect for further investigation

---

## 🔍 QA Approach

The automation was designed around more than simply checking whether the happy path works.

The testing strategy considers:

### Functional Testing

Validating that each signup step accepts valid information and progresses correctly.

### Negative Testing

Testing invalid and missing data to verify that the application prevents invalid submissions.

### Boundary Testing

Examples include:

* File size limits
* Numeric inputs
* Password requirements
* Phone number validation

### Integration Testing

The signup workflow integrates with an external email service for OTP verification.

The automation therefore tests the interaction between:

```text
Application
     ↕
Mail.tm API
     ↕
OTP Email
```

### State & Navigation Testing

The framework checks whether user-entered information remains available when navigating backward between signup steps.

### End-to-End Testing

The complete registration workflow is tested from account creation through final submission.

---

## 📈 What This Project Demonstrates

This project demonstrates practical experience with:

* UI automation
* Selenium WebDriver
* Java
* TestNG
* Maven
* API integration
* Temporary email automation
* OTP extraction
* Dynamic test data
* Explicit synchronization
* Negative testing
* Boundary testing
* End-to-end testing
* Test reporting
* Bug investigation
* Test suite organization
* Git/GitHub

---

## 📁 Project Artifacts

| Artifact                    | Purpose                                      |
| --------------------------- | -------------------------------------------- |
| `Bug_Report.pdf`            | Documented defects identified during testing |
| `demo.mp4`                  | Demonstration of the automation execution    |
| `README_execution_steps.md` | Detailed execution instructions              |
| `testng.xml`                | TestNG suite configuration                   |
| `pom.xml`                   | Maven dependencies and build configuration   |

---

## 🎥 Demo

A recorded demonstration of the automated signup flow is included in:

```text
demo.mp4
```

The video demonstrates the automation interacting with the application and progressing through the signup workflow.

---

## 📌 Execution Notes

* A fresh temporary email is created for each test execution.
* The test requires an active internet connection.
* Chrome is the browser target.
* ChromeDriver is automatically managed through WebDriverManager.
* OTP retrieval can take some time because the framework polls the external email service.
* Generated reports are stored under `target/`.
* The application and external Mail.tm service must be available for the complete flow to execute successfully.

---

## 🔮 Possible Improvements

If this framework were extended beyond the exercise, the following improvements would be considered:

### 1. Page Object Model

Separate each signup step into dedicated page classes:

```text
AccountPage
OtpPage
AgencyDetailsPage
ProfessionalExperiencePage
VerificationPage
```

This would improve maintainability as the application grows.

### 2. Configuration Management

Move environment-specific values into configuration files or environment variables:

```text
BASE_URL
BROWSER
OTP_TIMEOUT
TEST_PASSWORD
```

### 3. Cross-Browser Execution

Add support for:

```text
Chrome
Firefox
Edge
```

### 4. CI/CD Integration

Run the automated suite automatically through GitHub Actions or another CI platform.

A typical pipeline could be:

```text
Push / Pull Request
        ↓
Install Java
        ↓
Install Dependencies
        ↓
Run TestNG Suite
        ↓
Generate Allure Results
        ↓
Publish Test Report
```

### 5. Parallel Execution

TestNG parallel execution could be introduced once test-data isolation and external email-account handling are designed for concurrent execution.

### 6. Stronger Test Isolation

Credentials, generated data, and environment configuration should be fully externalized to make the suite safer and easier to execute across environments.

---

## 👤 Author

**Saurav Manandhar**

QA & Automation Engineer
Kathmandu, Nepal

GitHub:
https://github.com/SauravManandhar023

---

## 📄 License

This repository was created as a QA automation exercise and is intended primarily for demonstration and evaluation purposes.
