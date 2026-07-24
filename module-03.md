# Module 3: Agentic PR Automation & Documentation-as-Code

## Overview

Pull requests are the primary gateway for code entering a shared codebase. Traditionally, PR workflows are manual and slow—writing descriptions, assigning reviewers, running checks, and maintaining documentation. AI agents change this by automating the entire PR lifecycle: from opening PRs with rich context, to generating tests, to orchestrating reviews and keeping documentation in sync with code. This module covers all five pillars of agentic PR automation.

---

## 1. GitHub Copilot Agents

### What They Are

GitHub Copilot Agents are AI-powered agents that operate within the GitHub platform (and in compatible IDEs) to perform engineering tasks autonomously. They can read issues, plan implementations, write code across multiple files, open PRs, and request reviews—without requiring a developer to do each step manually.

### Agent Modes

| Mode | Description | Trigger |
|---|---|---|
| **Ask** | Answers questions about the codebase | Chat in IDE |
| **Edit** | Makes targeted code changes in the editor | Selected code + prompt |
| **Agent** | Autonomous multi-step task execution | Issue assignment or prompt |

### Example: Issue-to-PR with Copilot Agent

1. A GitHub issue is created: *"Add pagination to the `GET /products` endpoint."*
2. A developer assigns the issue to `@github-copilot`.
3. Copilot Agent:
   - Reads the issue description.
   - Explores the codebase to find `ProductController.java` and related files.
   - Implements pagination using Spring Data's `Pageable`.
   - Writes unit and integration tests (using H2).
   - Opens a PR with a detailed description linking back to the issue.
   - Requests a review from the team.

```java
// AI-generated change in ProductController.java
@GetMapping("/products")
public ResponseEntity<Page<ProductDTO>> getProducts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "id") String sortBy) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
    Page<ProductDTO> products = productService.findAll(pageable);
    return ResponseEntity.ok(products);
}
```

### Copilot Extensions

GitHub Copilot can be extended with custom agents (via the GitHub Apps framework) that have domain-specific knowledge—for example, an agent that knows your internal API standards and automatically flags violations in PRs.

---

## 2. Automated PR Workflows

### What It Means

Automated PR workflows combine AI with GitHub Actions to handle repetitive PR tasks: writing descriptions, labeling, size checking, assigning reviewers based on code ownership, and posting review summaries.

### Key Automations

#### a) AI-Generated PR Description

When a developer opens a PR with no description (or a minimal one), a GitHub Actions workflow triggers an AI agent to:
- Read the diff
- Summarize what changed and why
- List affected components
- Note any breaking changes

**Example GitHub Actions Workflow:**
```yaml
# .github/workflows/pr-description.yml
name: Auto-generate PR Description

on:
  pull_request:
    types: [opened]

jobs:
  generate-description:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
        with:
          fetch-depth: 0

      - name: Generate PR Description with AI
        uses: github/copilot-pr-description-action@v1
        with:
          github-token: ${{ secrets.GITHUB_TOKEN }}
```

#### b) Auto-Labeling by Change Type

```yaml
# .github/workflows/labeler.yml
name: Label PRs

on: [pull_request]

jobs:
  label:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/labeler@v5
        with:
          repo-token: "${{ secrets.GITHUB_TOKEN }}"
```

```yaml
# .github/labeler.yml
feature:
  - src/main/java/**
tests:
  - src/test/java/**
documentation:
  - docs/**
  - "**/*.md"
infrastructure:
  - Dockerfile
  - docker-compose.yml
  - .github/workflows/**
```

#### c) PR Size Guard

```yaml
# .github/workflows/pr-size.yml
name: PR Size Check

on: [pull_request]

jobs:
  size-check:
    runs-on: ubuntu-latest
    steps:
      - name: Check PR size
        uses: CodelyTV/pr-size-labeler@v1
        with:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          xs_max_size: 10
          s_max_size: 100
          m_max_size: 500
          l_max_size: 1000
          fail_if_xl: true
```

#### d) Reviewer Assignment by Code Ownership

```
# CODEOWNERS file
src/main/java/com/example/payment/    @payments-team
src/main/java/com/example/inventory/  @inventory-team
src/main/java/com/example/auth/       @security-team
docs/                                  @tech-writers
```

GitHub automatically assigns the right reviewers based on which files the PR touches.

### Full Automated PR Lifecycle

```mermaid
flowchart TD
    A[Developer pushes branch] --> B[PR opened]
    B --> C[AI generates PR description]
    B --> D[Labeler assigns labels]
    B --> E[CODEOWNERS assigns reviewers]
    B --> F[CI pipeline runs]
    F --> G{Tests pass?}
    G -- No --> H[AI analyzes failure and comments fix]
    G -- Yes --> I[AI posts review summary]
    I --> J[Human reviewer approves]
    J --> K[PR merged]
```

---

## 3. Documentation Generation

### Documentation-as-Code Philosophy

Documentation-as-Code treats documentation with the same discipline as source code:
- Stored in the repository alongside the code it describes.
- Updated in the same PR as the code change.
- Reviewed in the same pull request.
- Generated automatically where possible.

### Types of Documentation Generated in PR Workflows

#### a) OpenAPI / Swagger Spec from Code

With Spring Boot and `springdoc-openapi`, the API spec is generated from annotations:

```java
@Operation(summary = "Create a new order",
           description = "Places an order for the given cart items. " +
                         "Returns the created order with a unique ID.")
@ApiResponse(responseCode = "201", description = "Order created successfully")
@ApiResponse(responseCode = "400", description = "Invalid cart items")
@PostMapping("/orders")
public ResponseEntity<OrderDTO> createOrder(@RequestBody @Valid CartDTO cart) {
    return ResponseEntity.status(201).body(orderService.createOrder(cart));
}
```

AI can be prompted to add these annotations to existing controllers:

**Prompt:** *"Add `@Operation`, `@ApiResponse`, and `@Parameter` annotations to all endpoints in `ProductController.java` for OpenAPI documentation."*

#### b) Changelog Generation

A GitHub Actions workflow runs on PR merge to update `CHANGELOG.md`:

```yaml
- name: Update Changelog
  uses: TriPSs/conventional-changelog-action@v5
  with:
    github-token: ${{ secrets.GITHUB_TOKEN }}
    output-file: "CHANGELOG.md"
```

Commits following Conventional Commits format (`feat:`, `fix:`, `docs:`, `chore:`) are automatically categorized.

#### c) Architecture Decision Records (ADRs)

When significant design decisions are made in a PR, AI agents can generate an ADR:

**Prompt in PR comment:** *"@github-copilot Generate an ADR for the decision to use the Outbox Pattern for order event publishing."*

**AI-generated ADR:**
```markdown
# ADR-012: Use Outbox Pattern for Order Event Publishing

## Status
Accepted

## Context
Order events (ORDER_PLACED, ORDER_SHIPPED) must be reliably published to the
message broker (Apache Kafka). Direct publish-on-save risks losing events if
the broker is unavailable at the time of the database transaction.

## Decision
Implement the Transactional Outbox Pattern: events are written to an `outbox`
table within the same database transaction as the order update. A separate
poller reads from the outbox table and publishes to Kafka, then marks events
as published.

## Consequences
+ Events are never lost: they are committed to the database before publication.
+ Exactly-once delivery semantics (with idempotent consumers).
- Additional infrastructure: the outbox table and polling service.
- Slight latency increase (poll interval) between event creation and delivery.
```

---

## 4. Test Automation

### AI-Driven Test Generation in the PR Workflow

When a PR is opened, an AI agent can analyze the diff and automatically generate or suggest missing tests.

### Test Coverage Gate

```yaml
# .github/workflows/coverage.yml
name: Test Coverage Gate

on: [pull_request]

jobs:
  coverage:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Run tests with coverage
        run: ./gradlew test jacocoTestReport
      - name: Check coverage threshold
        uses: madrapps/jacoco-report@v1.6
        with:
          paths: build/reports/jacoco/test/jacocoTestReport.xml
          token: ${{ secrets.GITHUB_TOKEN }}
          min-coverage-overall: 80
          min-coverage-changed-files: 90
```

### AI Test Generation on PR Open

When new code is added without tests, the AI agent comments on the PR with suggested tests:

**Example AI PR comment:**
```
I noticed that `DiscountCalculator.applyBulkDiscount()` was added without tests.
Here are suggested test cases:

```java
@Test
void applyBulkDiscount_withQuantityAboveThreshold_appliesDiscount() {
    BigDecimal result = calculator.applyBulkDiscount(new BigDecimal("100.00"), 10);
    assertThat(result).isEqualByComparingTo("90.00"); // 10% bulk discount
}

@Test
void applyBulkDiscount_withQuantityBelowThreshold_noDiscount() {
    BigDecimal result = calculator.applyBulkDiscount(new BigDecimal("100.00"), 2);
    assertThat(result).isEqualByComparingTo("100.00");
}
```
Would you like me to add these to the PR?
```

### Mutation Testing with AI Analysis

Mutation testing tools (like PIT for Java) inject artificial bugs to verify tests catch them. AI interprets mutation reports:

```bash
./gradlew pitest

# AI analysis prompt:
> The PIT mutation report shows 23% of mutations survived in OrderService.java.
  Which test gaps does this indicate and what tests should I add?
```

**AI response:**
```
23% mutation survival in OrderService.java indicates weak assertions in existing
tests. Key gaps:

1. `processOrder()` – Boundary condition on minimum order value ($0.01) is 
   not tested. Mutations on the < operator survived.

2. `applyDiscount()` – The return value is tested but intermediate calculations 
   are not. Mutations on the multiplication factor survived.

Suggested additions:
- Test processOrder with order total exactly at the minimum threshold
- Assert the exact intermediate discount value, not just the final price
```

---

## 5. Review Orchestration

### What It Means

Review orchestration is the process of managing, coordinating, and summarizing code reviews using AI. This includes pre-review checks, AI-assisted review comments, reviewer assignment, and post-review summaries.

### Pre-Review Checks (AI Automated)

Before human reviewers even look at the PR, AI agents run automated checks:

| Check | What AI Verifies |
|---|---|
| Security scan | OWASP Top 10 patterns, hardcoded secrets, SQL injection risks |
| Style conformance | Code follows team conventions (naming, structure) |
| Test completeness | New code has corresponding tests |
| API contract | No breaking changes to existing endpoints |
| Documentation | Public methods have Javadoc; README updated if needed |

### Example: AI Security Review Comment

```
⚠️ Security Issue Detected (OWASP A03: Injection)

In `UserRepository.java` line 34:

  String query = "SELECT * FROM users WHERE name = '" + name + "'";

This is vulnerable to SQL injection. The `name` parameter is concatenated 
directly into the SQL string.

Fix using parameterized query:
  String query = "SELECT * FROM users WHERE name = ?";
  jdbcTemplate.query(query, new Object[]{name}, userRowMapper);

Or use Spring Data JPA with a repository method:
  Optional<User> findByName(String name);
```

### AI Review Summary

After all reviewers submit their feedback, an AI agent posts a consolidated summary:

```
## PR Review Summary

**PR:** #142 – Add product search with filters  
**Reviewers:** @alice (approved), @bob (changes requested), @charlie (approved)

### Changes Requested (2 items)
1. **@bob** – Line 87 in `SearchService.java`: Use `Specification` API instead 
   of raw JPQL for the filter query (better type safety and testability).
2. **@bob** – Missing test for the case where all filters are empty (should 
   return all products, paginated).

### Approved Items
- Pagination implementation ✅
- DTO mapping ✅  
- Input validation ✅

### Next Steps
- Address @bob's 2 comments
- Re-request review from @bob after changes
```

### Reviewer Assignment Intelligence

Beyond CODEOWNERS, AI-powered reviewer assignment considers:
- Who wrote the code being changed (original author gets notified)
- Who reviewed similar files recently (domain expertise)
- Team workload (avoid assigning to overloaded reviewers)
- Time zone (assign to reviewers who are currently active)

```yaml
# Example using GitHub auto-assign action
- name: Auto-assign reviewers
  uses: kentaro-m/auto-assign-action@v1.2.6
  with:
    configuration-path: '.github/auto_assign.yml'
```

```yaml
# .github/auto_assign.yml
addReviewers: true
numberOfReviewers: 2
reviewers:
  - alice
  - bob
  - charlie
  - diana
skipKeywords:
  - "[WIP]"
  - "draft"
```

---

## Summary

| Topic | Key Takeaway |
|---|---|
| GitHub Copilot Agents | AI agents autonomously go from issue to PR with code, tests, and descriptions |
| Automated PR workflows | GitHub Actions + AI automates labeling, descriptions, and reviewer assignment |
| Documentation generation | Docs are generated and updated in the same PR as code changes |
| Test automation | AI detects missing tests, generates suggestions, and enforces coverage gates |
| Review orchestration | AI pre-screens PRs for issues and summarizes human review feedback |

---

## Further Practice

1. Set up a GitHub Actions workflow that auto-labels PRs based on changed files.
2. Add a Jacoco coverage gate to your CI pipeline that blocks PRs below 80% coverage.
3. Use AI to add OpenAPI annotations to an existing Spring Boot controller.
4. Create a CODEOWNERS file for a multi-module project and test reviewer auto-assignment.
5. Prompt an AI agent to generate an ADR for a recent architectural decision in your project.
