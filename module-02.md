# Module 2: CLI Agents, Agentic PR Workflows & CI/CD Debugging

## Overview

AI is not confined to the editor. Command-line agents bring AI reasoning directly into the terminal, where developers build, test, and deploy software. This module covers how terminal-based AI agents diagnose build failures, troubleshoot CI/CD pipelines, perform root cause analysis, and help teams recover from broken workflows—all without leaving the shell.

---

## 1. Terminal-Based AI Agents

### What They Are

Terminal-based AI agents are CLI tools that accept natural language instructions, execute shell commands, read output, and reason about results—autonomously or interactively. Examples include:

- **GitHub Copilot CLI** (`gh copilot suggest`, `gh copilot explain`)
- **Warp AI** (AI-integrated terminal emulator)
- **Amazon Q Developer CLI**
- **Aider** (AI pair programmer in the terminal)

### Core Capabilities

| Capability | Description |
|---|---|
| Command suggestion | Translates natural language to shell commands |
| Command explanation | Explains what a complex shell command does |
| Error interpretation | Reads stderr/stdout and explains failures |
| Autonomous execution | Runs multi-step workflows with tool-use loops |

### Example: GitHub Copilot CLI

```bash
# Ask Copilot to suggest a command
gh copilot suggest "find all Java files modified in the last 7 days"

# Output:
# find . -name "*.java" -mtime -7

# Explain a cryptic command
gh copilot explain "awk '{print $2}' access.log | sort | uniq -c | sort -rn | head -10"

# Output:
# This command extracts the second field from each line of access.log (typically
# an IP address or URL), counts occurrences of each unique value, sorts them
# by frequency in descending order, and shows the top 10.
```

### Example: Aider — Autonomous CLI Agent

```bash
# Start an aider session with your codebase
aider src/main/java/com/example/OrderService.java

# In-session prompt:
> Refactor the processOrder method to use the Strategy pattern for payment processing.
```

Aider reads the file, plans the changes, writes them, and asks for confirmation—entirely in the terminal.

### Agent Loop Architecture

```
User Prompt
    ↓
Agent parses intent
    ↓
Agent selects tool (shell, file read, web search)
    ↓
Tool executes → Output returned to agent
    ↓
Agent reasons about output
    ↓
Agent produces next action or final answer
    ↑_______________ (loop until task complete)
```

---

## 2. Build Failure Analysis

### What It Means

When a build fails, the output log contains clues—compiler errors, missing dependencies, version conflicts—buried in hundreds of lines of output. AI agents can parse this output and explain the root cause in plain English.

### Common Build Failure Categories

| Category | Example |
|---|---|
| Compilation error | Incompatible types, missing method |
| Dependency conflict | Two libraries require different versions of a transitive dependency |
| Missing resource | Configuration file not found at expected path |
| Memory/timeout | JVM OOM during compilation |
| Plugin misconfiguration | Maven plugin goal bound incorrectly |

### Example: Maven Build Failure

**Terminal output (truncated):**
```
[ERROR] COMPILATION ERROR :
[ERROR] /src/main/java/com/example/OrderService.java:[42,18] error: cannot find symbol
        symbol: method getCustomerEmail()
        location: class Order
[ERROR] 1 error
[INFO] BUILD FAILURE
```

**AI Analysis (via CLI agent):**

```bash
# Pipe the build log to Copilot CLI
mvn clean package 2>&1 | gh copilot explain -

# Or paste into an agent:
> What does this Maven error mean and how do I fix it?
```

**AI response:**
```
The build failed because OrderService.java (line 42) calls `order.getCustomerEmail()`,
but this method does not exist on the `Order` class.

Possible causes:
1. The method was renamed (check git log for Order.java)
2. The method was moved to a different class (e.g., Customer)
3. The method was never added despite being referenced

Suggested fix: 
- Check `Order.java` for the correct method name (e.g., `getEmail()` or `getUser().getEmail()`)
- Or add the missing method to `Order.java` if it is genuinely absent
```

### Example: Gradle Dependency Conflict

```
> Could not resolve com.fasterxml.jackson.core:jackson-databind:2.15.0
  > Could not find com.fasterxml.jackson.core:jackson-databind:2.15.0
  Required by: project :api > org.springframework.boot:spring-boot-starter-web:3.1.0
```

**AI fix suggestion:**
```bash
# Add to build.gradle (AI-suggested)
configurations.all {
    resolutionStrategy.force 'com.fasterxml.jackson.core:jackson-databind:2.15.2'
}
```

---

## 3. CI/CD Troubleshooting

### What It Means

CI/CD pipelines (GitHub Actions, Jenkins, GitLab CI, Azure DevOps) fail for many reasons: environment mismatches, secret misconfiguration, network timeouts, test flakiness. AI agents can read pipeline logs and suggest targeted fixes.

### Troubleshooting Workflow with AI

```
1. Obtain the failed pipeline log (download from CI UI or via CLI)
2. Feed the log to an AI agent
3. AI identifies the failure point and category
4. AI suggests a fix (config change, retry logic, environment variable)
5. Developer applies fix, re-triggers pipeline
6. Verify pipeline passes
```

### Example: GitHub Actions Failure

**Failed workflow log:**
```yaml
Run ./gradlew test
FAILURE: Build failed with an exception.
* What went wrong:
Execution failed for task ':test'.
> There were failing tests. See the report at:
  file:///home/runner/work/myapp/myapp/build/reports/tests/test/index.html

org.springframework.beans.factory.BeanCreationException:
  Error creating bean with name 'dataSource':
  Could not load driver class: org.h2.Driver
```

**AI diagnosis:**
```
The CI test run failed because the H2 in-memory database driver is not on the 
test classpath. The test tries to autowire a DataSource using H2, but the driver 
class cannot be found.

Fix: Add H2 as a test dependency in build.gradle:

  testRuntimeOnly 'com.h2database:h2:2.2.224'

Also verify application-test.properties sets:
  spring.datasource.url=jdbc:h2:mem:testdb
  spring.datasource.driver-class-name=org.h2.Driver
```

### Example: Docker Build Failure in CI

```
Step 5/10 : RUN mvn clean package -DskipTests
 ---> [ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.11.0
      Source option 8 is no longer supported. Use 17 or later.
```

**AI fix suggestion:**
```dockerfile
# In Dockerfile, change:
FROM eclipse-temurin:17-jdk-alpine

# In pom.xml, ensure:
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>
```

---

## 4. Root Cause Analysis

### What It Means

Root cause analysis (RCA) goes beyond identifying *what* failed to understanding *why* it failed—so the same issue does not recur. AI agents accelerate RCA by correlating logs, traces, code changes, and deployment history.

### The 5-Whys Framework with AI

Traditional RCA uses "5 Whys"—asking "why?" repeatedly until the root cause is found. AI agents can automate this by correlating evidence.

**Example scenario:** Production service returning 500 errors after a deployment.

```
Why 1: Why are users seeing 500 errors?
  → NullPointerException in OrderController.checkout()

Why 2: Why is there a NullPointerException?
  → orderService.getActivePromotion() returns null when no promotion exists

Why 3: Why does getActivePromotion() return null?
  → Method was refactored to return Optional<Promotion> but callers were not updated

Why 4: Why were callers not updated?
  → Refactoring was done without running integration tests (CI was skipped with [skip ci])

Why 5: Why was CI skipped?
  → Developer was under time pressure and assumed the change was trivial

Root Cause: No guard against skipping CI for changes that affect public API contracts
Fix: Enforce CI required status checks on protected branches; add contract tests
```

### AI-Assisted RCA Example

**Prompt to CLI agent:**
```bash
> Analyze this stack trace and the git log for the last 3 commits. 
  What caused the NullPointerException?

[paste stack trace + git log output]
```

**AI response:**
```
Based on the stack trace and git log:

Commit abc1234 (2 hours ago) refactored `PromotionService.getActivePromotion()` 
from returning `Promotion` to returning `Optional<Promotion>`. 

However, OrderController.java (line 87) still calls `.getActivePromotion()` and 
uses the result directly without calling `.orElse(null)` or `.isPresent()` first.

When no active promotion exists, the Optional is empty, but the code treats it 
as a direct Promotion object, causing a NullPointerException when accessing 
`.getDiscountRate()` on line 89.

Fix:
  Optional<Promotion> promo = promotionService.getActivePromotion();
  if (promo.isPresent()) {
      order.setDiscount(promo.get().getDiscountRate());
  }
```

### Correlating Logs with Deployment Events

```bash
# AI agent prompt:
> The error rate spiked at 14:32 UTC. We deployed version 2.4.1 at 14:28 UTC.
  Here are the logs from 14:28-14:35. What changed and what is causing the errors?
```

AI agents can correlate:
- Error log timestamps with deployment timestamps
- Stack traces with code changes in the release
- Metric spikes with specific endpoints or database queries

---

## 5. Workflow Recovery

### What It Means

When a CI/CD pipeline, deployment, or development workflow breaks badly, recovering quickly is critical. AI agents help teams triage, plan recovery steps, and execute remediation—especially under pressure.

### Common Workflow Failures and Recovery Strategies

| Failure | Recovery Strategy |
|---|---|
| Broken main branch | Identify bad commit, revert it, re-run pipeline |
| Failed deployment (no rollback) | Redeploy previous artifact, diagnose the new version offline |
| Flaky test blocking PR merge | Quarantine test, create tracking issue, unblock PR |
| Secrets expired in CI | Rotate secret, update in CI secret store, re-trigger |
| Database migration failed mid-deployment | Run compensating migration, restore from backup if needed |

### Example: Reverting a Bad Commit via CLI Agent

```bash
# AI suggests the recovery steps:
gh copilot suggest "revert the last commit on main without deleting the work"

# Output:
git revert HEAD --no-commit
git commit -m "revert: undo breaking change in OrderService"
git push origin main
```

### Example: Unblocking a Flaky Test

**Prompt:**
```bash
> Test `OrderServiceTest.processOrder_withNetworkTimeout_retriesThreeTimes` 
  fails intermittently in CI but always passes locally. What is likely causing this?
```

**AI response:**
```
Intermittent failures that only occur in CI typically indicate:

1. Timing sensitivity: The test uses Thread.sleep() or a fixed timeout that 
   assumes a certain execution speed. CI runners are often slower than local machines.
   Fix: Use Awaitility instead of Thread.sleep() for async assertions.

2. Port conflict: The test starts an embedded server on a fixed port (e.g., 8080).
   If another test already bound that port, this test fails.
   Fix: Use @LocalServerPort and a random port: server.port=0

3. External dependency: The test calls a real external service (even in a test 
   profile). CI may block outbound network calls.
   Fix: Use @MockBean or WireMock to stub the external service.

Most likely cause given the test name: Timing sensitivity in retry logic.
```

### Recovery Checklist (AI-Generated)

When a production incident occurs, prompt your AI agent:

```
> Generate an incident recovery checklist for a Spring Boot service returning 
  503 errors after a database migration.
```

```
Incident Recovery Checklist:
☐ 1. Acknowledge the incident and notify stakeholders
☐ 2. Check service health endpoint (/actuator/health)
☐ 3. Review application logs for exceptions (last 30 minutes)
☐ 4. Check database connection pool metrics (active, pending, max)
☐ 5. Verify migration ran successfully (Flyway/Liquibase status table)
☐ 6. If migration failed: assess if rollback script exists; execute if safe
☐ 7. If migration succeeded but service fails: check for schema mismatch 
       between app version and DB version
☐ 8. Consider rolling back app deployment to previous version
☐ 9. Scale horizontally if load is causing connection exhaustion
☐ 10. Resolve, document timeline, schedule post-mortem
```

---

## Summary

| Topic | Key Takeaway |
|---|---|
| Terminal-based AI agents | AI reasoning directly in the shell; translates intent to commands |
| Build failure analysis | AI parses compiler and dependency errors and suggests targeted fixes |
| CI/CD troubleshooting | AI diagnoses pipeline failures from logs and suggests config fixes |
| Root cause analysis | AI correlates logs, stack traces, and code changes to find the true cause |
| Workflow recovery | AI generates recovery plans and commands to unblock broken workflows |

---

## Further Practice

1. Install GitHub Copilot CLI and use `gh copilot explain` on a complex shell pipeline.
2. Intentionally break a Maven/Gradle build and pipe the error log to an AI agent for diagnosis.
3. Create a GitHub Actions workflow, introduce a deliberate failure, and use AI to fix it.
4. Practice the 5-Whys technique on a past incident using an AI agent to help trace the cause.
5. Ask an AI agent to generate a recovery runbook for a service you maintain.
