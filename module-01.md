# Module 1: AI-Native IDEs & Repo-Aware Multi-File Engineering

## Overview

Modern AI-native IDEs go far beyond simple autocomplete. They understand your entire codebase—its structure, conventions, dependencies, and intent—and act as a collaborative engineering partner. This module explores how these tools enable repository-wide reasoning, multi-file changes, automated testing, documentation, and staged delivery.

---

## 1. Repository-Wide Context

### What It Means

Traditional code assistants operate on the file you have open. AI-native IDEs index and understand the **entire repository**—all files, directories, dependency graphs, and call chains—allowing the AI to reason about how a change in one file affects others.

### How It Works

- The IDE builds a semantic index of the codebase (AST parsing, symbol resolution, import graphs).
- When you ask a question or request a change, the AI retrieves relevant context across files rather than just the current buffer.
- Tools like GitHub Copilot Workspace, Cursor, and JetBrains AI Assistant use this to answer questions like: *"Which services call the `UserService.findById()` method?"*

### Example

**Scenario:** You rename a `UserService` class in a Spring Boot application.

Without repo-wide context, the IDE renames just the declaration. With repo-wide context:

```
Before (UserService.java):
public class UserService { ... }

Before (OrderController.java):
@Autowired private UserService userService;

Before (InvoiceService.java):
private final UserService userService;
```

The AI understands all three files are connected and suggests renaming all references atomically, including import statements and Spring Bean wiring.

### Key Benefits

- No more "grep and replace" across dozens of files.
- The AI can explain why a module exists based on how it is used, not just what it contains.
- Reduces context-switching between files when doing impact analysis.

---

## 2. Multi-File Refactoring

### What It Means

Refactoring—improving internal code structure without changing external behavior—often touches many files simultaneously. AI-native IDEs can plan and execute these changes holistically.

### Common Refactoring Scenarios

| Scenario | Files Typically Affected |
|---|---|
| Extract interface from a class | Interface file, implementing class, all injection points |
| Rename a REST endpoint | Controller, client code, OpenAPI spec, tests |
| Split a large service into smaller ones | Service class, configuration, tests, documentation |
| Migrate from `@Autowired` field injection to constructor injection | Every affected Spring bean |

### Example: Extracting an Interface

**Prompt to AI:** *"Extract an interface `IPaymentGateway` from `StripePaymentGateway` and update all injection points."*

**Before:**
```java
// StripePaymentGateway.java
@Service
public class StripePaymentGateway {
    public PaymentResult charge(Order order) { ... }
}

// CheckoutService.java
@Autowired
private StripePaymentGateway gateway;
```

**After (AI-generated across 3+ files):**
```java
// IPaymentGateway.java (new file)
public interface IPaymentGateway {
    PaymentResult charge(Order order);
}

// StripePaymentGateway.java
@Service
public class StripePaymentGateway implements IPaymentGateway {
    @Override
    public PaymentResult charge(Order order) { ... }
}

// CheckoutService.java
@Autowired
private IPaymentGateway gateway; // decoupled
```

### Best Practices

- Always review AI-generated refactoring diffs before committing.
- Use the AI to generate a migration plan first (a checklist of affected files), then execute file by file.
- Run tests after each logical batch of changes, not just at the end.

---

## 3. Test Generation

### What It Means

AI-native IDEs analyze your source code—method signatures, logic branches, edge cases, dependencies—and generate meaningful unit and integration tests automatically.

### What Good AI-Generated Tests Cover

- Happy path (normal inputs producing expected outputs)
- Edge cases (null inputs, empty collections, boundary values)
- Error paths (exceptions, invalid states)
- Mock setup for external dependencies

### Example: Unit Test Generation for a Java Service

**Source method:**
```java
// PricingService.java
public BigDecimal calculateDiscount(Order order, String couponCode) {
    if (order == null) throw new IllegalArgumentException("Order cannot be null");
    if ("SAVE10".equals(couponCode)) {
        return order.getTotal().multiply(BigDecimal.valueOf(0.10));
    }
    return BigDecimal.ZERO;
}
```

**AI-generated test (JUnit 5 + Mockito, H2 for integration context):**
```java
@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @InjectMocks
    private PricingService pricingService;

    @Test
    void calculateDiscount_withValidCoupon_returnsCorrectDiscount() {
        Order order = new Order();
        order.setTotal(new BigDecimal("100.00"));

        BigDecimal discount = pricingService.calculateDiscount(order, "SAVE10");

        assertThat(discount).isEqualByComparingTo("10.00");
    }

    @Test
    void calculateDiscount_withInvalidCoupon_returnsZero() {
        Order order = new Order();
        order.setTotal(new BigDecimal("100.00"));

        BigDecimal discount = pricingService.calculateDiscount(order, "INVALID");

        assertThat(discount).isEqualByComparingTo("0.00");
    }

    @Test
    void calculateDiscount_withNullOrder_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> pricingService.calculateDiscount(null, "SAVE10"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Order cannot be null");
    }
}
```

### Integration Test with H2

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = Replace.ANY) // uses H2 in-memory
class PricingServiceIntegrationTest {

    @Autowired
    private PricingService pricingService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void calculateDiscount_persistedOrder_returnsCorrectDiscount() {
        Order saved = orderRepository.save(new Order(new BigDecimal("200.00")));
        BigDecimal result = pricingService.calculateDiscount(saved, "SAVE10");
        assertThat(result).isEqualByComparingTo("20.00");
    }
}
```

> **Note:** Use H2 in-memory database for all unit and integration tests. Never use production databases in test contexts.

### AI Prompting Tips for Test Generation

- *"Generate unit tests for all public methods in `OrderService`, using JUnit 5 and Mockito."*
- *"Generate an integration test for the `POST /orders` endpoint using `@SpringBootTest` and H2."*
- *"Add a test case for the scenario where the inventory is zero."*

---

## 4. Documentation Generation

### What It Means

AI-native IDEs can read your code and produce human-readable documentation: Javadoc/docstrings, README sections, API descriptions, and architectural explanations.

### Types of Documentation AI Can Generate

| Type | Example Output |
|---|---|
| Method-level Javadoc | Describes parameters, return values, exceptions |
| Class-level summary | Explains the class responsibility and usage |
| REST API docs | OpenAPI YAML/JSON from controller annotations |
| README sections | Installation, usage, architecture overview |
| Architecture diagrams (as Mermaid) | Component and sequence diagrams |

### Example: Javadoc Generation

**Source:**
```java
public List<Product> searchProducts(String keyword, String category, int page) {
    // ...
}
```

**AI-generated Javadoc:**
```java
/**
 * Searches for products matching the given keyword within a specified category.
 *
 * <p>Results are paginated. The page index is zero-based.</p>
 *
 * @param keyword  the search term to match against product names and descriptions;
 *                 must not be {@code null} or empty
 * @param category the product category to filter results; use {@code "ALL"} for no filter
 * @param page     the zero-based page number for pagination
 * @return a list of matching {@link Product} objects; never {@code null},
 *         may be empty if no products match
 * @throws IllegalArgumentException if {@code keyword} is null or blank
 */
public List<Product> searchProducts(String keyword, String category, int page) {
```

### Example: Mermaid Sequence Diagram (AI-generated)

**Prompt:** *"Generate a sequence diagram for the order checkout flow."*

```mermaid
sequenceDiagram
    participant Client
    participant CheckoutController
    participant OrderService
    participant PaymentGateway
    participant Database

    Client->>CheckoutController: POST /checkout
    CheckoutController->>OrderService: createOrder(cartItems)
    OrderService->>Database: save(order)
    OrderService->>PaymentGateway: charge(order)
    PaymentGateway-->>OrderService: PaymentResult
    OrderService-->>CheckoutController: Order (with status)
    CheckoutController-->>Client: 201 Created
```

---

## 5. Staged Implementation

### What It Means

Large features cannot be safely implemented in a single monolithic commit. **Staged implementation** is the practice of breaking a feature into incremental, reviewable, testable steps—and using AI to plan and execute each stage.

### The Staged Implementation Workflow

```
Stage 1: Define contracts (interfaces, API specs, data models)
Stage 2: Implement core logic (service layer, domain objects)
Stage 3: Wire infrastructure (repositories, external adapters)
Stage 4: Add API layer (controllers, request/response DTOs)
Stage 5: Write tests (unit → integration → end-to-end)
Stage 6: Generate documentation
Stage 7: Code review and merge
```

### Example: Adding a Notification Feature

**Prompt to AI:** *"Plan the staged implementation of an email notification system for order status changes."*

**AI-generated plan:**

```
Stage 1 – Contracts
  - Create NotificationService interface with `sendOrderUpdate(Order, NotificationType)` method
  - Define NotificationType enum: ORDER_PLACED, ORDER_SHIPPED, ORDER_DELIVERED, ORDER_CANCELLED

Stage 2 – Domain Logic
  - Implement NotificationMessage value object (recipient, subject, body)
  - Implement template rendering logic

Stage 3 – Infrastructure
  - Create EmailNotificationAdapter implementing NotificationService
  - Configure JavaMailSender bean in application context

Stage 4 – Integration
  - Call NotificationService from OrderService on status transitions
  - Add @Async for non-blocking delivery

Stage 5 – Tests
  - Unit test: NotificationMessage rendering
  - Integration test: Full flow with MockMvc + H2 + MockBean for JavaMailSender

Stage 6 – Documentation
  - Update README with notification configuration guide
  - Add Javadoc to all new public APIs
```

### Why Stage It?

- Each stage produces a reviewable PR, keeping diffs small and focused.
- Failures are isolated to the stage where they occur.
- AI can generate each stage independently, reducing cognitive load.
- Teams can parallelize stages (e.g., infrastructure and domain logic simultaneously).

---

## Summary

| Topic | Key Takeaway |
|---|---|
| Repository-wide context | AI reasons across all files, not just the open one |
| Multi-file refactoring | AI plans and executes changes across the entire codebase |
| Test generation | AI produces unit, integration, and edge-case tests automatically |
| Documentation generation | AI writes Javadoc, READMEs, and architecture diagrams |
| Staged implementation | Large features are broken into safe, reviewable increments |

---

## Further Practice

1. Open a Spring Boot project and prompt your AI IDE: *"List all classes that depend on `UserService` and show the impact of renaming it."*
2. Ask the AI to generate tests for a method with at least three branches.
3. Request a Mermaid sequence diagram for any existing REST API flow in your codebase.
4. Practice staged implementation by prompting the AI for a step-by-step plan before writing any code.
