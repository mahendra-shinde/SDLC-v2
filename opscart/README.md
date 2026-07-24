# OpsCart Demo Project

OpsCart is a sample Spring Boot project used in Module 02 to practice:

- terminal-based AI workflows with GitHub Copilot
- build failure analysis
- CI/CD troubleshooting
- root cause analysis
- workflow recovery

## Requirements

- Java 17+
- Maven 3.9+

## Run

```bash
mvn spring-boot:run
```

## Test

```bash
mvn clean test
```

## Key Endpoints

- `POST /orders/checkout?promoCode=SAVE10`
- `GET /orders/{id}`

Sample request body:

```json
{
  "total": 100.00
}
```

## Copilot CLI Prompts

- `Explain this Maven error and propose the minimal safe fix.`
- `Find all call sites of getActivePromotion and identify null-safety risks.`
- `Generate a rollback runbook if a promotion contract change breaks checkout.`

## Copilot PR Guide

Use the detailed manual guide to raise PRs with Copilot assistance (without auto-generating PRs):

- `GITHUB_COPILOT_PR_GUIDE.md`
