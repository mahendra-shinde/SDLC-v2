# Module 3 Demo: OpsCart Continuation (Agentic PR Automation & Documentation-as-Code)

## Overview

This is a direct continuation of the existing `opscart` project created in Module 2.

In this module, you do not start a new codebase. Instead, you layer PR automation and documentation-as-code on top of OpsCart to implement:

1. GitHub Copilot agent-driven PR flow
2. Automated PR workflows
3. Documentation-as-code
4. Test automation
5. Review orchestration

---

## 1. Reuse the Existing OpsCart Project

Use the existing folder:

```text
AI-SDLC-L2/
├── opscart/
│   ├── src/main/java/com/example/opscart/...
│   ├── src/test/java/com/example/opscart/...
│   └── .github/workflows/...
├── module-02-demo.md
└── module-03-demo.md
```

You already have these core pieces from Module 2:

- Checkout endpoint
- Promotion logic with `Optional`
- Unit + H2 integration tests
- Base CI workflow

---

## 2. New Files Added for Module 3 in OpsCart

This continuation adds the following automation files:

- `.github/pull_request_template.md`
- `.github/CODEOWNERS`
- `.github/labeler.yml`
- `.github/auto_assign.yml`
- `.github/workflows/pr-automation.yml`
- `.github/workflows/coverage.yml`
- `GITHUB_COPILOT_PR_GUIDE.md` (step-by-step manual PR flow using Copilot)

And updates:

- `pom.xml` with JaCoCo coverage checks during `verify`

---

## 3. Demo A: Copilot Agent-Driven PR from an Issue

### Sample Issue

Create issue:

```text
Title: Add promo code normalization and regression tests

Description:
- Normalize promo code input by trimming spaces and uppercasing.
- Ensure checkout works for " save10 " and "Save20".
- Add/adjust unit + integration tests.
- Update PR summary using PR template.
```

### Copilot Agent Prompt

```text
Use OpsCart codebase. Implement promo code normalization in OrderService and/or PromotionService,
add tests for mixed-case/whitespace promo input, and prepare a PR description using the repository template.
```

### Expected Implementation Touchpoints

- `src/main/java/com/example/opscart/service/PromotionService.java`
- `src/test/java/com/example/opscart/service/OrderServiceTest.java`
- `src/test/java/com/example/opscart/integration/CheckoutIntegrationTest.java`

---

## 4. Demo B: Automated PR Workflows in OpsCart

### 4.1 Labels from Changed Files

Workflow: `.github/workflows/pr-automation.yml`  
Config: `.github/labeler.yml`

Behavior:

- Changes in `src/main/java/**` get `feature`
- Changes in `src/test/java/**` get `tests`
- Changes in `**/*.md` get `documentation`
- Changes in workflows, `Dockerfile`, or `pom.xml` get `infrastructure`

### 4.2 Automatic Reviewer Assignment

Workflow uses `.github/auto_assign.yml`.

Behavior:

- On PR open/sync/reopen, two reviewers are auto-assigned.
- Draft/WIP PRs are skipped.

### 4.3 PR Summary Comment

`pr-automation.yml` posts a summary comment with:

- PR metadata (author, branches)
- action checklist (`mvn -B clean verify`, H2 test checks, review resolution)

---

## 5. Demo C: Documentation-as-Code

### 5.1 PR Template Enforcement

File: `.github/pull_request_template.md`

Every PR now includes structured sections:

- Summary
- Linked issue
- Type of change
- OpsCart impact areas (`OrderService`, `PromotionService`, CI, etc.)
- Validation checklist
- Copilot prompt/output notes

### 5.2 CODEOWNERS for Domain Reviews

File: `.github/CODEOWNERS`

This routes reviews by area:

- Controller/service changes -> backend team
- Test changes -> QA team
- Workflow changes -> DevOps team

This is docs-as-code because ownership policy is versioned in the repo and reviewed via PR.

---

## 6. Demo D: Test Automation + Coverage Gate

### 6.1 JaCoCo Coverage in Build

`pom.xml` now runs:

- `jacoco:prepare-agent`
- `jacoco:report`
- `jacoco:check`

on `verify`, enforcing a minimum line coverage threshold.

### 6.2 Coverage Workflow

File: `.github/workflows/coverage.yml`

On every PR:

1. Run `mvn -B clean verify`
2. Fail if tests or JaCoCo checks fail
3. Upload coverage HTML report as an artifact (`target/site/jacoco`)

---

## 7. Demo E: Review Orchestration (End-to-End)

### PR Lifecycle in OpsCart

```mermaid
flowchart TD
    A[Issue Created] --> B[Copilot Agent Implements Change]
    B --> C[PR Opened with Template]
    C --> D[PR Automation Workflow]
    D --> D1[Apply Labels]
    D --> D2[Assign Reviewers]
    D --> D3[Post PR Summary Comment]
    C --> E[CI Build and Tests]
    C --> F[Coverage Gate]
    D2 --> G[CODEOWNERS Review]
    E --> H{Pass?}
    F --> H
    H -- Yes --> I[Merge]
    H -- No --> J[Copilot + Human Fixes]
    J --> C
```

---

## 8. Hands-On Commands (Continuation)

Run from repo root:

```bash
cd opscart
mvn clean verify
```

Open a feature branch and simulate a PR change:

```bash
git checkout -b feature/promo-normalization
# edit PromotionService + tests
git add .
git commit -m "feat: normalize promo code input and add regression tests"
git push -u origin feature/promo-normalization
```

Then open PR with GitHub CLI:

```bash
gh pr create --fill
```

For a full manual walkthrough (including Copilot prompts, validation checklist, and review-ready PR writing), follow:

```text
opscart/GITHUB_COPILOT_PR_GUIDE.md
```

Expected GitHub behavior after PR opens:

1. PR template is pre-filled.
2. Labels are applied automatically.
3. Reviewers are auto-assigned.
4. CI and coverage workflows run.
5. PR summary comment is posted.

---

## 9. Copilot Prompt Library for OpsCart (Module 3)

- `Using OpsCart, summarize this PR diff by business impact and technical risk.`
- `Find missing tests for changes in PromotionService and generate them.`
- `Draft PR description using the repository PR template sections.`
- `Explain why this PR failed coverage and suggest the minimal set of tests to pass.`
- `List CODEOWNERS who should review this PR and why.`

---

## 10. Success Criteria

You have completed Module 3 continuation when:

1. `mvn clean verify` passes locally in `opscart`.
2. A PR uses the template sections.
3. Labels + auto-assignment + summary comment run automatically.
4. Coverage workflow passes and uploads JaCoCo report artifact.
5. Reviewers from CODEOWNERS are requested for changed areas.
