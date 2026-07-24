# Module 2 Demo: Sample Java Project with GitHub Copilot

## Overview

This demo builds a realistic Java/Spring Boot project named **OpsCart** to practice Module 2 topics:

- Terminal-based AI agents
- Build failure analysis
- CI/CD troubleshooting
- Root cause analysis
- Workflow recovery

The focus is operational debugging with GitHub Copilot in terminal and GitHub PR/CI workflows.

**Stack:** Java 17, Spring Boot 3.x, Maven, JUnit 5, H2 (tests), GitHub Actions, Docker

---

## 1. Project Setup

### Project Structure

```text
opscart/
├── pom.xml
├── Dockerfile
├── .github/
│   └── workflows/
│       ├── ci.yml
│       └── docker.yml
├── src/
│   ├── main/java/com/example/opscart/
│   │   ├── OpsCartApplication.java
│   │   ├── controller/OrderController.java
│   │   ├── service/OrderService.java
│   │   ├── service/PromotionService.java
│   │   ├── model/Order.java
│   │   ├── repository/OrderRepository.java
│   │   └── exception/GlobalExceptionHandler.java
│   ├── main/resources/
│   │   └── application.yml
│   └── test/
│       ├── java/com/example/opscart/service/OrderServiceTest.java
│       └── resources/application-test.yml
└── README.md
```

### `pom.xml` (core dependencies)

```xml
<properties>
  <java.version>17</java.version>
</properties>

<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>

  <!-- H2 for test scope -->
  <dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
  </dependency>

  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

### `src/test/resources/application-test.yml`

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:opscart_test;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
```

---

## 2. Starter Code (Intentionally Fragile for Demo)

### `OrderService.java`

```java
@Service
public class OrderService {

    private final PromotionService promotionService;

    public OrderService(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    public BigDecimal calculateFinalPrice(BigDecimal total, String promoCode) {
        // Intentionally risky for demo: no null guard
        BigDecimal discountRate = promotionService.getActivePromotion(promoCode).getDiscountRate();
        return total.subtract(total.multiply(discountRate));
    }
}
```

### `PromotionService.java`

```java
@Service
public class PromotionService {

    // Intentionally returns null if promo does not exist
    public Promotion getActivePromotion(String code) {
        if ("SAVE10".equals(code)) {
            return new Promotion(new BigDecimal("0.10"));
        }
        return null;
    }
}
```

This gives us realistic failure paths for CI and RCA.

---

## 3. Demo A: Terminal-Based AI Agents

### Goal
Use GitHub Copilot from terminal to explore and operate on the codebase.

### Commands

```bash
# Explain a complex command
gh copilot explain "find . -name '*.java' | xargs grep -n 'getActivePromotion'"

# Suggest a command from plain English
gh copilot suggest "run only OrderService unit tests with Maven"

# Suggest cleanup command
gh copilot suggest "delete all target folders recursively"
```

### Expected Copilot Outcomes

- Explains command behavior before execution
- Proposes precise Maven filters like:
  - `mvn -Dtest=OrderServiceTest test`
- Reduces syntax mistakes in one-off shell usage

### Practical Prompt

```text
In this repository, find all call sites of getActivePromotion and summarize risk if it returns null.
```

---

## 4. Demo B: Build Failure Analysis

### Inject a Compilation Failure

Change `OrderService.java` to call a method that does not exist:

```java
BigDecimal discountRate = promotionService.getPromotionRate(promoCode);
```

### Run Build

```bash
mvn clean test
```

### Typical Error

```text
[ERROR] cannot find symbol
  symbol:   method getPromotionRate(java.lang.String)
  location: variable promotionService of type PromotionService
```

### Copilot Debug Prompt

```text
Explain this Maven compilation error and propose the safest fix with minimal code changes.
```

### Expected Copilot Fix

- Either restore `getActivePromotion(...).getDiscountRate()`
- Or add `getPromotionRate(...)` adapter method in `PromotionService`

Example safe adapter:

```java
public BigDecimal getPromotionRate(String code) {
    Promotion promo = getActivePromotion(code);
    return promo == null ? BigDecimal.ZERO : promo.getDiscountRate();
}
```

Then `OrderService` can call `getPromotionRate(...)` without NPE risk.

---

## 5. Demo C: CI/CD Troubleshooting (GitHub Actions)

### `ci.yml`

```yaml
name: CI

on:
  pull_request:
  push:
    branches: [ main ]

jobs:
  build-and-test:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        distribution: temurin
        java-version: 17

      - name: Build and test
        run: mvn -B clean verify
```

### Intentional Workflow Bug
The YAML indentation is broken (`uses`/`with` not nested under step). Pipeline fails before running Maven.

### Copilot Prompt

```text
This GitHub Actions workflow fails with YAML/schema error. Fix indentation and validate step structure.
```

### Corrected Section

```yaml
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
```

### Next Failure Scenario: Missing H2 in CI Tests
If tests need H2 and dependency was removed accidentally, CI fails with:

```text
Could not load driver class: org.h2.Driver
```

Copilot diagnosis should suggest restoring test-scope H2 dependency and `application-test.yml` correctness.

---

## 6. Demo D: Root Cause Analysis

### Incident Setup
A PR refactors `PromotionService.getActivePromotion` to return `Optional<Promotion>` but `OrderService` still treats it as nullable object.

Refactor:

```java
public Optional<Promotion> getActivePromotion(String code) {
    if ("SAVE10".equals(code)) {
        return Optional.of(new Promotion(new BigDecimal("0.10")));
    }
    return Optional.empty();
}
```

Broken caller (not updated):

```java
BigDecimal discountRate = promotionService.getActivePromotion(promoCode).getDiscountRate();
```

### Runtime Failure

```text
java.lang.NoSuchMethodError or compilation mismatch depending on signature changes
```

or

```text
NullPointerException / type error in caller after partial refactor
```

### RCA Prompt to Copilot

```text
Given this stack trace and last 3 commits, identify root cause, trigger commit, and the smallest safe patch.
```

### Expected RCA Output Pattern

1. **Symptom:** checkout endpoint returns 500
2. **Trigger:** commit changing `PromotionService` contract
3. **Cause:** callers not migrated to new `Optional` API
4. **Fix:** update all call sites and add contract tests
5. **Prevention:** CI rule requiring full test suite on service-signature changes

### Safe Fix Example

```java
BigDecimal discountRate = promotionService
    .getActivePromotion(promoCode)
    .map(Promotion::getDiscountRate)
    .orElse(BigDecimal.ZERO);
```

---

## 7. Demo E: Workflow Recovery

### Scenario
A bad commit merged to `main` breaks production price calculation.

### Recovery Plan with Copilot

Prompt:

```text
Generate a safe recovery sequence: revert bad commit, run verification, open hotfix PR, and redeploy.
```

Suggested command flow:

```bash
# 1. Identify bad commit
git log --oneline -n 10

# 2. Revert without rewriting history
git revert <bad_commit_sha>

# 3. Verify locally
mvn clean verify

# 4. Push hotfix branch
git checkout -b hotfix/revert-promo-contract
git push -u origin hotfix/revert-promo-contract

# 5. Open PR via GitHub CLI
gh pr create --title "hotfix: revert broken promotion contract" \
  --body "Reverts commit <sha> that broke order pricing path"
```

### Add Guardrails After Recovery

- Require PR checks before merge to `main`
- Block direct pushes to protected branches
- Add integration test for `/orders/checkout` with invalid promo code

---

## 8. End-to-End Demo Flow (Runbook)

Use this in a live training session.

1. Bootstrap project and run baseline tests.
2. Show Copilot terminal command explanation.
3. Introduce a compile failure and let Copilot diagnose.
4. Break CI YAML and repair with Copilot.
5. Introduce contract refactor bug and perform RCA.
6. Simulate bad merge and perform workflow recovery.
7. Add postmortem actions (tests + branch protection).

---

## 9. Suggested Tests for This Module Demo

### Unit Test (`OrderServiceTest`)

```java
@Test
void calculateFinalPrice_whenPromoMissing_returnsOriginalTotal() {
    BigDecimal result = orderService.calculateFinalPrice(new BigDecimal("100.00"), "NA");
    assertThat(result).isEqualByComparingTo("100.00");
}
```

### Integration Test (`CheckoutIntegrationTest`, with H2)

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutIntegrationTest {
    // verify endpoint returns 200 for valid promo and 200 with no-discount for invalid promo
}
```

### Contract Test Idea

- If `PromotionService` signature changes, fail fast unless all consumers are updated.
- Enforce with compile-time checks plus integration suite in CI.

---

## 10. Copilot Prompt Library for Module 2

- `Explain this Maven error and show the minimal fix.`
- `Find all call sites impacted by changing PromotionService return type.`
- `Summarize root cause from this stack trace and git log.`
- `Generate a rollback/hotfix runbook for this failed deployment.`
- `Propose branch protection and CI guardrails to prevent recurrence.`
- `Write a postmortem summary: impact, timeline, RCA, actions.`

---

## 11. Key Learning Outcomes Mapped to Module 2

| Module 2 Topic | Demo Outcome |
|---|---|
| Terminal-based AI agents | Copilot CLI used for command generation and explanation |
| Build failure analysis | Maven compile/runtime failures diagnosed and fixed |
| CI/CD troubleshooting | GitHub Actions YAML and dependency/test-classpath issues resolved |
| Root cause analysis | Contract-refactor incident traced to trigger commit and caller mismatch |
| Workflow recovery | Safe revert/hotfix procedure executed and hardened with guardrails |

---

## 12. Optional Stretch Exercise

Create a second service (`InventoryService`) and introduce a flaky test using fixed `Thread.sleep`. Ask Copilot to replace timing-based assertions with Awaitility and explain why CI-only flakiness occurs.
