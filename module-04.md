# Module 4: Multi-Agent Engineering & DevOps

## Overview

As AI matures from a single assistant to a network of specialized agents, software engineering enters a new paradigm: **multi-agent systems**. Multiple AI agents collaborate—each owning a domain—to plan, build, test, deploy, and monitor software. This module covers how to design multi-agent workflows, govern AI in enterprise settings, drive adoption, build intelligent observability, and apply AI to platform engineering.

---

## 1. Multi-Agent Workflows

### What They Are

A multi-agent workflow is a coordinated system where multiple AI agents, each with a defined role and toolset, work together to accomplish a complex engineering task. Unlike a single agent that does everything, each agent specializes and hands off work to the next.

### Agent Roles in Software Engineering

| Agent | Responsibility | Tools |
|---|---|---|
| **Planner Agent** | Breaks user intent into sub-tasks | Codebase search, issue tracker |
| **Coder Agent** | Writes and modifies code | File editor, compiler |
| **Tester Agent** | Generates and runs tests | Test runner, coverage tools |
| **Reviewer Agent** | Reviews code for issues | Static analysis, linting |
| **Deployer Agent** | Triggers and monitors deployments | CI/CD APIs, Kubernetes |
| **Observer Agent** | Monitors production and alerts | Logs, metrics, traces |

### Example: Feature Implementation with Multi-Agent System

**User request:** *"Add a loyalty points feature: customers earn 1 point per dollar spent."*

```
Planner Agent:
  → Reads codebase, identifies Order, Customer, and Payment domains
  → Creates sub-tasks:
      1. Add `loyaltyPoints` field to Customer entity
      2. Create LoyaltyService with `calculatePoints(Order)` logic
      3. Call LoyaltyService from OrderService on payment completion
      4. Expose GET /customers/{id}/loyalty-points endpoint
      5. Write unit and integration tests (H2)
      6. Update API documentation

Coder Agent (receives sub-tasks 1-4):
  → Modifies Customer.java, creates LoyaltyService.java
  → Updates OrderService.java to call LoyaltyService
  → Adds CustomerController endpoint

Tester Agent (receives sub-task 5):
  → Generates unit tests for LoyaltyService
  → Generates integration test with H2 for full flow

Reviewer Agent:
  → Checks for null handling, security issues, code style

Deployer Agent:
  → Opens PR, triggers CI, monitors test results
```

### Agent Communication Patterns

#### Orchestrator-Worker Pattern
A central orchestrator agent delegates tasks to worker agents and collects results.

```
Orchestrator
  ├── Worker A: Implement service layer
  ├── Worker B: Write tests
  └── Worker C: Update documentation
```

#### Peer-to-Peer (Reactive) Pattern
Agents react to each other's outputs without a central coordinator.

```
Coder Agent commits code
  → triggers Tester Agent (watches for file changes)
    → Tester Agent reports coverage drop
      → triggers Coder Agent to add missing tests
```

#### Blackboard Pattern
All agents share a common "blackboard" (shared memory or issue tracker) and pick up tasks they can handle.

```
Blackboard: [Task: Fix flaky test] [Task: Add pagination] [Task: Update README]
  → Tester Agent picks up "Fix flaky test"
  → Coder Agent picks up "Add pagination"
  → Docs Agent picks up "Update README"
```

### Example: Multi-Agent System Architecture

```mermaid
graph TD
    User([User / Product Manager]) -->|Issue / Feature Request| Planner
    Planner -->|Sub-tasks| Coder
    Planner -->|Sub-tasks| Tester
    Coder -->|Code changes| Reviewer
    Reviewer -->|Approved diff| Deployer
    Tester -->|Test results| Reviewer
    Deployer -->|Deployment event| Observer
    Observer -->|Alerts / Metrics| Planner
    Observer -->|Incident| Coder
```

---

## 2. Governance

### Why Governance Matters

Multi-agent systems can act with significant autonomy—writing code, opening PRs, deploying services. Without governance, agents can:
- Introduce security vulnerabilities
- Break production systems
- Violate compliance requirements
- Make irreversible changes

### Governance Pillars

| Pillar | Description |
|---|---|
| **Authorization** | Define what each agent is allowed to do |
| **Auditability** | Log every action an agent takes, with rationale |
| **Human-in-the-Loop** | Require human approval for high-impact actions |
| **Policy Enforcement** | Codify rules agents must follow (e.g., no direct prod DB access) |
| **Rate Limiting** | Prevent runaway agents from consuming resources |

### Agent Authorization Model

Define agent capabilities using a permission matrix:

| Agent | Read Code | Write Code | Open PR | Deploy to Staging | Deploy to Production |
|---|---|---|---|---|---|
| Planner | ✅ | ❌ | ❌ | ❌ | ❌ |
| Coder | ✅ | ✅ | ✅ | ❌ | ❌ |
| Tester | ✅ | ✅ (test files only) | ✅ | ❌ | ❌ |
| Deployer | ✅ | ❌ | ❌ | ✅ | ❌ |
| Senior Deployer | ✅ | ❌ | ❌ | ✅ | ✅ (with human approval) |

### Human-in-the-Loop (HITL) Checkpoints

Not every action should be automated. HITL checkpoints ensure critical decisions get human review:

```
Low Risk  → Fully automated (generate tests, update comments)
Medium Risk → AI acts, human reviews before merge (code changes, new files)
High Risk  → AI proposes, human approves before action (production deploy, 
             database migration, secret rotation)
Critical  → Human-initiated only (delete production data, remove security controls)
```

**Example HITL workflow for production deployment:**

```yaml
# GitHub Actions with manual approval gate
jobs:
  deploy-staging:
    runs-on: ubuntu-latest
    # automated
    steps:
      - name: Deploy to staging
        run: ./deploy.sh staging

  deploy-production:
    runs-on: ubuntu-latest
    needs: deploy-staging
    environment:
      name: production
      url: https://app.example.com
    # requires manual approval from a designated reviewer
    steps:
      - name: Deploy to production
        run: ./deploy.sh production
```

### Audit Logging for Agent Actions

Every agent action should be logged with sufficient context to reconstruct what happened and why:

```json
{
  "timestamp": "2026-07-24T10:32:15Z",
  "agent": "CodingAgent-v2",
  "action": "modify_file",
  "target": "src/main/java/com/example/OrderService.java",
  "reason": "Added null check for optional promotion as requested in task #4",
  "triggered_by": "PlannerAgent",
  "triggered_by_task": "TASK-142",
  "diff_summary": "Added Optional.isPresent() guard at line 87",
  "human_approved": false,
  "approval_required": false
}
```

### Policy-as-Code

Encode governance rules in code that agents must query before acting:

```python
# Example governance policy check
def can_agent_deploy(agent_id: str, environment: str) -> bool:
    policy = load_policy(agent_id)
    if environment == "production":
        return policy.requires_human_approval  # always True for production
    if environment == "staging":
        return policy.can_deploy_staging
    return False
```

---

## 3. Enterprise Adoption

### The Adoption Journey

Enterprise adoption of multi-agent AI follows a maturity curve:

```
Level 0 – No AI
Level 1 – AI Assist (individual developers use Copilot for suggestions)
Level 2 – AI Automate (CI/CD pipelines include AI steps: test gen, PR descriptions)
Level 3 – AI Orchestrate (multi-agent workflows for feature delivery)
Level 4 – AI Native (AI is the primary driver; humans set intent and approve outcomes)
```

### Common Enterprise Barriers and Solutions

| Barrier | Solution |
|---|---|
| Security concerns (data leaving the org) | Use on-premise or VPC-deployed models; configure data residency |
| Developer resistance | Start with low-friction wins (PR descriptions, test gen); show ROI |
| Quality fears (AI writes bad code) | Enforce review gates; use AI for suggestions, humans for approval |
| Compliance requirements | Audit logs, policy-as-code, model access controls |
| Tool fragmentation | Standardize on a platform (GitHub Copilot Enterprise, Azure AI) |

### Measuring Adoption and ROI

Track these metrics to demonstrate value:

| Metric | What It Measures |
|---|---|
| PR cycle time | Time from PR open to merge (AI should reduce this) |
| Code review turnaround | Time from PR open to first review comment |
| Test coverage delta | Does AI-generated code maintain/improve coverage? |
| Defect escape rate | Do AI-assisted PRs have fewer production bugs? |
| Developer satisfaction (DORA) | Developer experience survey scores |

### Change Management for Teams

Rolling out multi-agent AI to an engineering team:

```
Phase 1 – Awareness (Week 1-2)
  - Demo sessions: show what agents can do on real codebases
  - Address fears: AI replaces work, not people

Phase 2 – Pilot (Week 3-6)
  - 2-3 volunteer developers use agents on real features
  - Collect friction points and unexpected behaviors
  - Establish team norms (when to accept AI suggestions, when to override)

Phase 3 – Rollout (Week 7-12)
  - Enable for the whole team
  - Set up guardrails (HITL checkpoints, coverage gates)
  - Appoint an "AI champion" per team to help others and collect feedback

Phase 4 – Optimization (Ongoing)
  - Review agent performance monthly
  - Fine-tune prompts, policies, and workflows
  - Share learnings across teams
```

### Example: Responsible AI Policy for Engineering Teams

```markdown
## AI Code Policy

1. All AI-generated code must be reviewed by a human before merging to main.
2. AI agents may not push directly to protected branches.
3. Production deployments always require a human approval step.
4. AI agents must not access production databases directly.
5. All agent actions are logged and retained for 90 days.
6. Developers are responsible for the correctness of code they merge,
   regardless of whether it was AI-generated.
```

---

## 4. Intelligent Observability

### What It Means

Intelligent observability is the application of AI to the "three pillars" of observability—**logs, metrics, and traces**—to move from reactive monitoring (alert fires → human investigates) to proactive, AI-driven operations (AI detects anomaly → AI diagnoses → AI proposes fix).

### Traditional vs. Intelligent Observability

| Dimension | Traditional | Intelligent |
|---|---|---|
| Alert triggering | Threshold-based rules | Anomaly detection (ML) |
| Root cause | Manual log search | AI correlates logs + traces + deployments |
| Incident response | Human reads runbook | AI generates step-by-step resolution |
| Capacity planning | Fixed rules or manual review | AI forecasts based on trends |
| Documentation | Post-incident report (manual) | Auto-generated from incident timeline |

### Example: AI-Powered Log Analysis

**Spring Boot application logs (excerpt):**
```
2026-07-24 14:32:01 ERROR OrderService - Failed to process order: ORD-9921
  java.sql.SQLTimeoutException: Timeout after 30000ms
    at com.zaxxer.hikari.pool.ProxyConnection.commit(ProxyConnection.java:133)
    ...
2026-07-24 14:32:03 WARN  HikariPool - Connection pool exhausted (max=10, active=10, idle=0)
2026-07-24 14:32:15 ERROR OrderService - Failed to process order: ORD-9922
```

**AI analysis (from observability platform or CLI agent):**
```
Pattern detected: Connection pool exhaustion (HikariCP)

Root cause: The connection pool is fully saturated (10/10 connections in use).
New requests are timing out waiting for a connection.

Likely trigger: Increased order volume between 14:30-14:35 (42% above baseline).

Immediate mitigation options:
1. Increase pool size temporarily: spring.datasource.hikari.maximum-pool-size=20
2. Identify and terminate long-running queries holding connections:
   SELECT pid, query, now()-query_start AS duration FROM pg_stat_activity 
   WHERE state = 'active' ORDER BY duration DESC;

Long-term fix:
- Add async processing for non-critical order steps (email notifications)
- Implement a queue for order processing under high load
- Review queries in OrderService for N+1 patterns
```

### Distributed Tracing with AI

In a microservices architecture, a single user request touches many services. AI traces the full request path to pinpoint where latency or errors occur:

```
Request: POST /checkout (total: 3,240ms) ← user-visible latency

  ├── AuthService.validate()          45ms  ✅
  ├── CartService.getCart()           38ms  ✅
  ├── InventoryService.reserve()    2,840ms ⚠️ ← SLOW
  │     └── DB query: SELECT ... (no index on product_sku column)
  ├── PaymentService.charge()        280ms  ✅
  └── NotificationService.send()      37ms  ✅

AI Recommendation:
  Add index on inventory.product_sku column.
  Estimated improvement: 2,800ms → 15ms for this query.
```

### AI-Generated Runbooks

When an alert fires, AI generates a contextual runbook based on the specific error:

```
🚨 Alert: OrderService error rate > 5% (current: 8.3%)

AI-Generated Runbook:
━━━━━━━━━━━━━━━━━━━━

1. Verify the scope of the issue
   kubectl get pods -n production | grep order-service
   kubectl logs -l app=order-service --since=10m | grep ERROR | head -50

2. Check recent deployments
   kubectl rollout history deployment/order-service

3. If deployment < 30 min ago, consider rollback:
   kubectl rollout undo deployment/order-service

4. Check database connectivity
   kubectl exec -it $(kubectl get pod -l app=order-service -o jsonpath='{.items[0].metadata.name}') \
     -- curl -s http://localhost:8080/actuator/health/db

5. Escalate if unresolved after 15 min: page @on-call-team
```

### Proactive Anomaly Detection

AI observability tools detect problems before they become incidents:

| Anomaly Type | Example | AI Action |
|---|---|---|
| Memory leak | Heap usage growing 2% per hour for 6 hours | Alert + link to likely code location |
| Latency creep | P99 response time up 40% over 24h | Correlate with recent deployments |
| Error rate spike | 500s up 3x after deployment | Recommend rollback, link to PR |
| Capacity risk | Disk usage projected to fill in 48h | Generate infrastructure scaling request |

---

## 5. Platform Engineering Practices

### What Platform Engineering Means

Platform Engineering is the discipline of building internal developer platforms (IDPs) that provide self-service capabilities to development teams. AI supercharges platform engineering by making the platform intelligent, adaptive, and proactive.

### Core Platform Engineering Concerns

| Concern | Traditional Approach | AI-Enhanced Approach |
|---|---|---|
| Scaffolding new services | Manual template copying | AI generates full service skeleton from description |
| Environment provisioning | Ticket to ops team | AI interprets Terraform/Pulumi intent and provisions automatically |
| Incident response | Alert → Human reads runbook | AI diagnoses, generates runbook, executes safe remediation |
| Documentation | Manual wiki updates | AI updates docs on every code change |
| Golden path enforcement | Linters and templates | AI explains deviations and suggests conforming alternatives |

### Example: AI-Driven Service Scaffolding

A developer tells the platform:

```
Create a new Spring Boot microservice called "inventory-service" that:
- Exposes REST endpoints for product stock management
- Uses PostgreSQL (Flyway migrations)
- Publishes events to Kafka on stock changes
- Follows our standard project structure
```

The platform AI generates:

```
inventory-service/
├── src/
│   ├── main/java/com/example/inventory/
│   │   ├── InventoryServiceApplication.java
│   │   ├── controller/StockController.java
│   │   ├── service/StockService.java
│   │   ├── repository/StockRepository.java
│   │   ├── model/StockItem.java
│   │   ├── event/StockChangedEvent.java
│   │   └── kafka/StockEventPublisher.java
│   ├── main/resources/
│   │   ├── application.yml
│   │   ├── application-test.yml   ← H2 config for tests
│   │   └── db/migration/
│   │       └── V1__create_stock_table.sql
│   └── test/java/com/example/inventory/
│       ├── controller/StockControllerTest.java
│       └── service/StockServiceTest.java
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

All files are pre-populated with standard boilerplate, dependency configuration, and test setup using H2.

### Golden Path: Paved Road for Developers

The "golden path" is the recommended, well-supported way to build and deploy services in an organization. AI enforces it:

```
Developer creates a PR that uses a non-standard logging library
  ↓
AI Reviewer detects deviation from golden path
  ↓
AI Comment:
  "This PR uses `log4j` directly. Our platform standard is SLF4J with Logback,
   configured centrally in `platform-logging-config:2.1.0`.

   Replace:
     import org.apache.log4j.Logger;
     private static final Logger log = Logger.getLogger(MyService.class);

   With:
     import org.slf4j.Logger;
     import org.slf4j.LoggerFactory;
     private static final Logger log = LoggerFactory.getLogger(MyService.class);

   This ensures logs flow to our centralized ELK stack."
```

### Infrastructure-as-Code with AI

AI accelerates infrastructure automation:

**Developer prompt:**
```
Provision a Kubernetes deployment for inventory-service with:
- 3 replicas
- 512Mi memory limit
- Horizontal pod autoscaling (min 3, max 10, CPU threshold 70%)
- Liveness and readiness probes on /actuator/health
```

**AI-generated Kubernetes manifest:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: inventory-service
  namespace: production
spec:
  replicas: 3
  selector:
    matchLabels:
      app: inventory-service
  template:
    metadata:
      labels:
        app: inventory-service
    spec:
      containers:
        - name: inventory-service
          image: myregistry/inventory-service:latest
          resources:
            requests:
              memory: "256Mi"
              cpu: "250m"
            limits:
              memory: "512Mi"
              cpu: "500m"
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 15
            periodSeconds: 5
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: inventory-service-hpa
  namespace: production
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: inventory-service
  minReplicas: 3
  maxReplicas: 10
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
```

### AI-Assisted Capacity Planning

AI analyzes historical usage to forecast future infrastructure needs:

```
Based on traffic data from the last 90 days:

Current state:
- inventory-service averages 1,200 requests/minute on weekdays
- Peak load: 4,800 req/min (Black Friday, last year)
- Current capacity: 3 pods × 800 req/min = 2,400 req/min

Forecast:
- Q4 traffic is projected to increase 60% year-over-year
- Expected peak: ~7,680 req/min

Recommendation:
- Increase HPA max-replicas from 10 to 15 before October
- Enable pre-scaling schedule: scale to 8 replicas starting 08:00 on Black Friday
- Consider database connection pool expansion (current max-pool-size=10 will bottleneck at 6+ pods)
```

---

## Summary

| Topic | Key Takeaway |
|---|---|
| Multi-agent workflows | Specialized agents collaborate to plan, build, test, and deploy software |
| Governance | Authorization, HITL checkpoints, audit logs, and policy-as-code keep agents safe |
| Enterprise adoption | Adoption is a phased journey; measure ROI and manage change carefully |
| Intelligent observability | AI transforms monitoring from reactive alerting to proactive diagnosis |
| Platform engineering | AI powers self-service platforms, golden paths, IaC generation, and capacity planning |

---

## Further Practice

1. Design a multi-agent workflow for a feature in your current project: define at least 3 agent roles, their responsibilities, and how they hand off to each other.
2. Draft an AI governance policy for your team covering authorization levels, audit requirements, and HITL checkpoints.
3. Set up a Spring Boot Actuator health endpoint and connect it to a monitoring tool (Grafana, Datadog, or Azure Monitor). Explore AI-powered alerting features.
4. Prompt an AI agent to generate a Kubernetes deployment manifest for one of your services.
5. Identify a "golden path" violation in your codebase and write a custom AI reviewer rule to catch it automatically.
