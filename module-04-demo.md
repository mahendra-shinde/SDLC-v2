# Module 4 Demo: Multi-Agent Engineering with AI-Neutral Agent Packs

## Overview

This demo shows how to create and run a **multi-agent setup** using GitHub Copilot, while keeping all agent definitions **AI-neutral** so they can be reused with other tools.

You will:

1. Create a reusable agent directory in your user home.
2. Use GitHub Copilot prompts to generate multiple agent files.
3. Keep agent specs vendor-neutral (plain Markdown + YAML frontmatter).
4. Run an end-to-end flow on the OpsCart project.

---

## 1. Goal and Design

### Why AI-Neutral

AI-neutral agent files avoid product-specific syntax and rely on:

- clear role definition
- explicit input/output contracts
- guardrails and acceptance criteria
- handoff rules between agents

This lets you run the same files with Copilot, Cursor, Claude, OpenHands, or custom agent runners.

### Agent Set for This Demo

- `planner.agent.md`
- `implementer.agent.md`
- `tester.agent.md`
- `reviewer.agent.md`
- `release.agent.md`

---

## 2. Create Agent Workspace in User Home

Run in PowerShell:

```powershell
$AgentRoot = Join-Path $HOME ".ai-agents/module-04"
New-Item -ItemType Directory -Force -Path $AgentRoot | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $AgentRoot "agents") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $AgentRoot "playbooks") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $AgentRoot "runs") | Out-Null
```

Expected folder layout:

```text
%USERPROFILE%/.ai-agents/module-04/
├── agents/
├── playbooks/
└── runs/
```

---

## 3. Use GitHub Copilot to Generate Multiple Agents

In VS Code Chat, point Copilot to your home folder target and ask it to generate each file.

### 3.1 Planner Agent

Copilot prompt:

```text
Create file at $HOME/.ai-agents/module-04/agents/planner.agent.md.
Use AI-neutral markdown with YAML frontmatter.
Role: Planner agent for Java/Spring projects.
Must include: mission, inputs, outputs, task decomposition rules,
risk tags, and handoff contract to implementer.
No tool-vendor specific syntax.
```

### 3.2 Implementer Agent

Copilot prompt:

```text
Create file at $HOME/.ai-agents/module-04/agents/implementer.agent.md.
AI-neutral markdown + YAML frontmatter.
Role: implement scoped code changes in Java 17 Spring Boot.
Include: coding constraints, backward compatibility rules,
small-diff policy, and handoff contract to tester.
No vendor-specific commands.
```

### 3.3 Tester Agent

Copilot prompt:

```text
Create file at $HOME/.ai-agents/module-04/agents/tester.agent.md.
AI-neutral markdown + YAML frontmatter.
Role: generate/execute unit + integration tests.
Use H2 for unit and integration tests.
Include: test matrix, failure triage, flaky test rules,
and handoff contract to reviewer.
```

### 3.4 Reviewer Agent

Copilot prompt:

```text
Create file at $HOME/.ai-agents/module-04/agents/reviewer.agent.md.
AI-neutral markdown + YAML frontmatter.
Role: review for defects, regression risk, security, and maintainability.
Include severity model (S0-S3), required evidence,
and pass/fail contract to release.
```

### 3.5 Release Agent

Copilot prompt:

```text
Create file at $HOME/.ai-agents/module-04/agents/release.agent.md.
AI-neutral markdown + YAML frontmatter.
Role: release readiness and deployment checklist.
Include rollback criteria, observability checks,
change log requirements, and final go/no-go output format.
```

---

## 4. AI-Neutral Agent File Template

Use this baseline template for every agent:

```markdown
---
name: planner
version: 1
purpose: Break a feature request into executable engineering tasks.
inputs:
  - feature_request
  - repo_context
outputs:
  - task_plan
  - risks
handoff_to:
  - implementer
constraints:
  - Keep tasks atomic and testable.
  - No direct production changes.
---

# Mission
Describe what success looks like for this role.

# Workflow
1. Analyze request.
2. Map impacted modules.
3. Produce tasks with acceptance criteria.

# Output Contract
Return:
- summary
- numbered tasks
- risks with severity
- explicit handoff payload
```

This format is intentionally plain so any AI tool can parse it.

---

## 5. Add a Shared Playbook (Cross-Agent Rules)

Create `%USERPROFILE%/.ai-agents/module-04/playbooks/engineering-playbook.md`:

```markdown
# Engineering Playbook

## Runtime and Test Rules
- Java 17+ only.
- Never use Java 8 or lower.
- Use H2 for unit and integration tests.

## Change Rules
- Prefer minimal diffs.
- Preserve public API unless requirement says otherwise.
- Add or update tests for behavior changes.

## Quality Gates
- Build passes.
- Tests pass.
- Reviewer reports no S0/S1 defects.
```

---

## 6. Demo Run on OpsCart (End-to-End)

### Scenario

Feature request: "Add support for promo code `SAVE15` and ensure checkout pricing remains correct."

### Execution Sequence

1. `planner` creates task list and risk report.
2. `implementer` applies changes in service/model layers.
3. `tester` adds unit + integration tests (H2).
4. `reviewer` posts findings with severity.
5. `release` produces go/no-go decision.

### Example Handoff Chain

```mermaid
flowchart LR
    A[Feature Request] --> B[Planner Agent]
    B --> C[Implementer Agent]
    C --> D[Tester Agent]
    D --> E[Reviewer Agent]
    E --> F[Release Agent]
    F --> G[Deployment Decision]
```

---

## 7. Optional: Export Agents into Other Tools

Because files are home-scoped and vendor-neutral, you can:

1. Point any AI tool to `%USERPROFILE%/.ai-agents/module-04/agents`.
2. Reuse the same role contracts.
3. Keep one source of truth for agent behavior.

---

## 8. Validation Checklist

- Agent files exist in user home:
  - `%USERPROFILE%/.ai-agents/module-04/agents/planner.agent.md`
  - `%USERPROFILE%/.ai-agents/module-04/agents/implementer.agent.md`
  - `%USERPROFILE%/.ai-agents/module-04/agents/tester.agent.md`
  - `%USERPROFILE%/.ai-agents/module-04/agents/reviewer.agent.md`
  - `%USERPROFILE%/.ai-agents/module-04/agents/release.agent.md`
- Playbook exists in user home:
  - `%USERPROFILE%/.ai-agents/module-04/playbooks/engineering-playbook.md`
- Specs are plain Markdown + YAML frontmatter.
- No tool-specific syntax required for core behavior.

---

## 9. Quick Copilot Prompt Pack

Use these in order:

```text
Generate planner.agent.md using the AI-neutral template and Java/Spring focus.
```

```text
Generate implementer.agent.md with strict small-diff policy and API compatibility checks.
```

```text
Generate tester.agent.md that enforces H2-based unit/integration testing and failure triage.
```

```text
Generate reviewer.agent.md with S0-S3 severity model and concrete evidence requirements.
```

```text
Generate release.agent.md with deployment checklist, rollback triggers, and go/no-go schema.
```

This completes the Module 4 demo with a reusable, AI-neutral multi-agent setup stored in your home directory.
