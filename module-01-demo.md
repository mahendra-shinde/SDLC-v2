# Module 1 Demo: Sample Java Project with GitHub Copilot

## Overview

This demo walks through a Spring Boot e-commerce project called **ShopEase** to illustrate every concept from Module 1 using real GitHub Copilot prompts and the code they produce. You will work through repository-wide context, multi-file refactoring, test generation, documentation generation, and staged implementation — all driven by Copilot.

**Stack:** Java 17, Spring Boot 3.x, Spring Data JPA, H2 (tests), Maven

---

## Project Structure

```
shopease/
├── pom.xml
└── src/
    ├── main/java/com/example/shopease/
    │   ├── ShopEaseApplication.java
    │   ├── controller/
    │   │   ├── OrderController.java
    │   │   └── ProductController.java
    │   ├── service/
    │   │   ├── OrderService.java
    │   │   ├── PricingService.java
    │   │   └── InventoryService.java
    │   ├── repository/
    │   │   ├── OrderRepository.java
    │   │   └── ProductRepository.java
    │   └── model/
    │       ├── Order.java
    │       ├── OrderItem.java
    │       └── Product.java
    └── test/java/com/example/shopease/
        ├── service/
        │   ├── OrderServiceTest.java
        │   └── PricingServiceTest.java
        └── integration/
            └── OrderControllerIntegrationTest.java
```

---

## Step 0: Project Bootstrap

### pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.0</version>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>shopease</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>shopease</name>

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
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- H2 in-memory DB for tests -->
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

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### src/main/resources/application.properties

```properties
# Runtime datasource (PostgreSQL / any DB)
spring.datasource.url=jdbc:postgresql://localhost:5432/shopease
spring.datasource.username=shopease_user
spring.datasource.password=changeme
spring.jpa.hibernate.ddl-auto=validate
```

### src/test/resources/application-test.properties

```properties
# H2 in-memory DB — used automatically for all tests
spring.datasource.url=jdbc:h2:mem:shopease_test;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

---

## Step 1: Starter Code (Before Copilot)

These are the intentionally simplified files you start with. Each section below shows what Copilot does to them.

### model/Product.java

```java
package com.example.shopease.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private BigDecimal price;
    private int stockQuantity;

    // getters and setters omitted for brevity
}
```

### model/Order.java

```java
package com.example.shopease.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private BigDecimal total;
    private String status;
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL)
    private List<OrderItem> items;

    // getters and setters omitted for brevity
}
```

### service/PricingService.java (starter — intentionally incomplete)

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class PricingService {

    public BigDecimal calculateDiscount(Order order, String couponCode) {
        // TODO: implement coupon logic
        return BigDecimal.ZERO;
    }
}
```

### service/OrderService.java (starter)

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import com.example.shopease.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PricingService pricingService;

    public OrderService(OrderRepository orderRepository, PricingService pricingService) {
        this.orderRepository = orderRepository;
        this.pricingService = pricingService;
    }

    public Order placeOrder(Order order, String couponCode) {
        // TODO: apply discount, set status, save
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}
```

---

## Demo 1 — Repository-Wide Context

### Scenario

You want to understand the impact of adding a `discountedTotal` field to the `Order` entity. Before writing a single line of code, ask Copilot.

### Copilot Prompt (in VS Code Chat — `Ctrl+Shift+I`)

```
@workspace Which classes read or write the `total` field on the Order entity?
What would break if I added a `discountedTotal` field alongside it?
```

### What Copilot Returns

```
Based on the codebase:

Classes that READ `order.total`:
- PricingService.calculateDiscount() — uses total as the basis for discount calculation
- OrderController.createOrder()      — returns total in the response body
- OrderServiceTest (line 34)         — asserts total equals expected value

Classes that WRITE `order.total`:
- OrderService.placeOrder()          — sets total before save

Impact of adding `discountedTotal`:
1. OrderService.placeOrder() must compute and set `discountedTotal` using PricingService
2. OrderController response DTO should expose `discountedTotal` to API consumers
3. OrderServiceTest assertions should be updated to also verify `discountedTotal`
4. Database migration required: ALTER TABLE orders ADD COLUMN discounted_total DECIMAL(19,2)
```

> **What this demonstrates:** Copilot scanned the entire repo, identified all read/write points, and produced an impact analysis — without you opening a single file.

---

## Demo 2 — Multi-File Refactoring

### Scenario

`PricingService` is called from `OrderService`, `OrderController`, and a test. You want to extract an `IPricingService` interface so the payment gateway can be swapped.

### Copilot Prompt

```
@workspace Extract an interface `IPricingService` from `PricingService` 
and update all injection points across the codebase to use the interface type.
```

### Copilot-Generated: IPricingService.java (new file)

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import java.math.BigDecimal;

public interface IPricingService {

    /**
     * Calculates the discount amount for the given order and coupon code.
     *
     * @param order      the order to which the coupon applies
     * @param couponCode the promotional coupon code entered by the customer
     * @return the discount amount; {@link BigDecimal#ZERO} if the coupon is invalid
     */
    BigDecimal calculateDiscount(Order order, String couponCode);
}
```

### Copilot-Updated: PricingService.java

```java
@Service
public class PricingService implements IPricingService {   // ← implements added

    @Override
    public BigDecimal calculateDiscount(Order order, String couponCode) {
        if (order == null) throw new IllegalArgumentException("Order cannot be null");
        if ("SAVE10".equals(couponCode)) {
            return order.getTotal().multiply(BigDecimal.valueOf(0.10));
        }
        if ("SAVE20".equals(couponCode)) {
            return order.getTotal().multiply(BigDecimal.valueOf(0.20));
        }
        return BigDecimal.ZERO;
    }
}
```

### Copilot-Updated: OrderService.java

```java
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final IPricingService pricingService;   // ← interface, not concrete class

    public OrderService(OrderRepository orderRepository, IPricingService pricingService) {
        this.orderRepository = orderRepository;
        this.pricingService = pricingService;
    }

    public Order placeOrder(Order order, String couponCode) {
        BigDecimal discount = pricingService.calculateDiscount(order, couponCode);
        order.setDiscountedTotal(order.getTotal().subtract(discount));
        order.setStatus("PLACED");
        order.setCreatedAt(java.time.LocalDateTime.now());
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}
```

> **What this demonstrates:** Copilot touched 3 files simultaneously — created the interface, updated the implementation to use `implements`, and replaced the concrete injection point in `OrderService` — in a single agent action.

---

## Demo 3 — Test Generation

### Scenario

`PricingService.calculateDiscount()` now has real logic. Ask Copilot to generate complete tests.

### Copilot Prompt

```
Generate complete JUnit 5 unit tests for PricingService.calculateDiscount().
Cover: valid coupon SAVE10, valid coupon SAVE20, invalid coupon, null order.
Use Mockito where appropriate.
```

### Copilot-Generated: PricingServiceTest.java

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class PricingServiceTest {

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService();
    }

    @Test
    @DisplayName("SAVE10 coupon deducts 10% of order total")
    void calculateDiscount_save10Coupon_returns10Percent() {
        Order order = orderWithTotal("200.00");

        BigDecimal discount = pricingService.calculateDiscount(order, "SAVE10");

        assertThat(discount).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("SAVE20 coupon deducts 20% of order total")
    void calculateDiscount_save20Coupon_returns20Percent() {
        Order order = orderWithTotal("200.00");

        BigDecimal discount = pricingService.calculateDiscount(order, "SAVE20");

        assertThat(discount).isEqualByComparingTo("40.00");
    }

    @Test
    @DisplayName("Unknown coupon returns zero discount")
    void calculateDiscount_unknownCoupon_returnsZero() {
        Order order = orderWithTotal("200.00");

        BigDecimal discount = pricingService.calculateDiscount(order, "BOGUS");

        assertThat(discount).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Null coupon returns zero discount")
    void calculateDiscount_nullCoupon_returnsZero() {
        Order order = orderWithTotal("200.00");

        BigDecimal discount = pricingService.calculateDiscount(order, null);

        assertThat(discount).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Null order throws IllegalArgumentException")
    void calculateDiscount_nullOrder_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> pricingService.calculateDiscount(null, "SAVE10"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order cannot be null");
    }

    @ParameterizedTest
    @CsvSource({
        "100.00, SAVE10, 10.00",
        "100.00, SAVE20, 20.00",
        "250.00, SAVE10, 25.00",
        "250.00, SAVE20, 50.00"
    })
    @DisplayName("Parameterized discount calculations are correct")
    void calculateDiscount_variousOrders_correct(
            String total, String coupon, String expectedDiscount) {
        Order order = orderWithTotal(total);

        BigDecimal discount = pricingService.calculateDiscount(order, coupon);

        assertThat(discount).isEqualByComparingTo(expectedDiscount);
    }

    // Helper
    private Order orderWithTotal(String total) {
        Order order = new Order();
        order.setTotal(new BigDecimal(total));
        return order;
    }
}
```

### Copilot-Generated: OrderControllerIntegrationTest.java (H2)

```java
package com.example.shopease.integration;

import com.example.shopease.model.Order;
import com.example.shopease.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")   // loads application-test.properties → H2
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        orderRepository.deleteAll();
    }

    @Test
    void placeOrder_withValidCoupon_returnsDiscountedTotal() throws Exception {
        Order order = new Order();
        order.setCustomerId(1L);
        order.setTotal(new BigDecimal("100.00"));

        mockMvc.perform(post("/orders?coupon=SAVE10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.discountedTotal").value(90.00))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void placeOrder_withNoCoupon_totalUnchanged() throws Exception {
        Order order = new Order();
        order.setCustomerId(1L);
        order.setTotal(new BigDecimal("150.00"));

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.discountedTotal").value(150.00));
    }

    @Test
    void getOrdersByCustomer_returnsOnlyThatCustomersOrders() throws Exception {
        mockMvc.perform(get("/orders/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
```

> **What this demonstrates:** Copilot produced both unit tests (fast, no Spring context) and integration tests (full Spring context, H2 in-memory DB) from a single prompt, covering happy paths, edge cases, and parameterized cases.

---

## Demo 4 — Documentation Generation

### Scenario

`OrderService` has no Javadoc. You also want an architecture diagram generated.

### Copilot Prompt

```
Add Javadoc to all public methods in OrderService.java.
Then generate a Mermaid sequence diagram for the placeOrder flow.
```

### Copilot-Updated: OrderService.java (with Javadoc)

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import com.example.shopease.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core service responsible for managing the order lifecycle in ShopEase.
 *
 * <p>Coordinates with {@link IPricingService} for discount calculation
 * and delegates persistence to {@link OrderRepository}.</p>
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final IPricingService pricingService;

    public OrderService(OrderRepository orderRepository, IPricingService pricingService) {
        this.orderRepository = orderRepository;
        this.pricingService = pricingService;
    }

    /**
     * Places a new order, applying any applicable coupon discount.
     *
     * <p>The method calculates the discount via {@link IPricingService},
     * sets the {@code discountedTotal}, marks the order as {@code PLACED},
     * and persists it.</p>
     *
     * @param order      the order to place; must not be {@code null} and must
     *                   have a non-null {@code total}
     * @param couponCode an optional promotional code; pass {@code null} or an
     *                   empty string if no coupon applies
     * @return the persisted {@link Order} with its generated ID, status, and
     *         discounted total populated
     * @throws IllegalArgumentException if {@code order} is {@code null}
     */
    public Order placeOrder(Order order, String couponCode) {
        if (order == null) throw new IllegalArgumentException("Order cannot be null");
        BigDecimal discount = pricingService.calculateDiscount(order, couponCode);
        order.setDiscountedTotal(order.getTotal().subtract(discount));
        order.setStatus("PLACED");
        order.setCreatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    /**
     * Retrieves all orders placed by a specific customer.
     *
     * @param customerId the unique identifier of the customer
     * @return a list of {@link Order} objects for that customer;
     *         never {@code null}, may be empty
     */
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}
```

### Copilot-Generated: Sequence Diagram (paste into any Mermaid renderer)

```mermaid
sequenceDiagram
    participant Client
    participant OrderController
    participant OrderService
    participant PricingService
    participant OrderRepository

    Client->>OrderController: POST /orders?coupon=SAVE10
    OrderController->>OrderService: placeOrder(order, "SAVE10")
    OrderService->>PricingService: calculateDiscount(order, "SAVE10")
    PricingService-->>OrderService: BigDecimal(10.00)
    OrderService->>OrderService: setDiscountedTotal(90.00)
    OrderService->>OrderService: setStatus("PLACED")
    OrderService->>OrderRepository: save(order)
    OrderRepository-->>OrderService: Order (id=1, status=PLACED)
    OrderService-->>OrderController: Order (id=1, discountedTotal=90.00)
    OrderController-->>Client: 201 Created { id:1, discountedTotal:90.00 }
```

> **What this demonstrates:** Copilot generated precise Javadoc (parameter contracts, return values, exceptions) and a correct sequence diagram matching the actual call chain — purely from reading the source code.

---

## Demo 5 — Staged Implementation

### Scenario

Product Manager requests: *"Add an inventory reservation feature — when an order is placed, product stock must be reduced. If stock is insufficient, the order must be rejected."*

Instead of implementing everything at once, you use Copilot to plan and execute staged delivery.

### Stage 1: Define the Contract

#### Copilot Prompt

```
Create an IInventoryService interface with a method to reserve stock 
for an order. Include a custom InsufficientStockException.
```

#### Copilot-Generated: IInventoryService.java

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;

/**
 * Defines the contract for inventory management operations.
 */
public interface IInventoryService {

    /**
     * Reserves stock for all items in the given order.
     *
     * @param order the order for which to reserve stock
     * @throws InsufficientStockException if any item in the order exceeds
     *                                    the available stock quantity
     */
    void reserveStock(Order order) throws InsufficientStockException;
}
```

#### Copilot-Generated: InsufficientStockException.java

```java
package com.example.shopease.service;

/**
 * Thrown when an order cannot be fulfilled due to insufficient product stock.
 */
public class InsufficientStockException extends RuntimeException {

    private final Long productId;
    private final int requested;
    private final int available;

    public InsufficientStockException(Long productId, int requested, int available) {
        super(String.format(
            "Insufficient stock for product %d: requested %d, available %d",
            productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    public Long getProductId() { return productId; }
    public int getRequested()  { return requested; }
    public int getAvailable()  { return available; }
}
```

### Stage 2: Implement Core Logic

#### Copilot Prompt

```
Implement InventoryService implementing IInventoryService.
Use ProductRepository to load stock, validate quantities, and decrement stock.
```

#### Copilot-Generated: InventoryService.java

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import com.example.shopease.model.OrderItem;
import com.example.shopease.model.Product;
import com.example.shopease.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService implements IInventoryService {

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void reserveStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + item.getProductId()));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                        product.getId(),
                        item.getQuantity(),
                        product.getStockQuantity());
            }
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }
    }
}
```

### Stage 3: Wire into OrderService

#### Copilot Prompt

```
Update OrderService.placeOrder() to call IInventoryService.reserveStock() 
before saving the order. If InsufficientStockException is thrown, 
set order status to REJECTED and do not save.
```

#### Copilot-Updated: OrderService.placeOrder()

```java
public Order placeOrder(Order order, String couponCode) {
    if (order == null) throw new IllegalArgumentException("Order cannot be null");

    try {
        inventoryService.reserveStock(order);           // Stage 3 addition
    } catch (InsufficientStockException ex) {
        order.setStatus("REJECTED");
        order.setCreatedAt(LocalDateTime.now());
        return order;   // not persisted — return rejected order to caller
    }

    BigDecimal discount = pricingService.calculateDiscount(order, couponCode);
    order.setDiscountedTotal(order.getTotal().subtract(discount));
    order.setStatus("PLACED");
    order.setCreatedAt(LocalDateTime.now());
    return orderRepository.save(order);
}
```

### Stage 4: Tests for Inventory Feature

#### Copilot Prompt

```
Generate unit tests for InventoryService.reserveStock() covering:
sufficient stock, insufficient stock, product not found.
Also add a test to OrderServiceTest verifying that placing an order 
with insufficient stock returns status REJECTED.
Use H2 for integration tests.
```

#### Copilot-Generated: InventoryServiceTest.java

```java
package com.example.shopease.service;

import com.example.shopease.model.Order;
import com.example.shopease.model.OrderItem;
import com.example.shopease.model.Product;
import com.example.shopease.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void reserveStock_sufficientStock_decrementsQuantity() {
        Product product = productWithStock(1L, 10);
        Order order = orderWithItem(1L, 3);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        inventoryService.reserveStock(order);

        assertThat(product.getStockQuantity()).isEqualTo(7);
        verify(productRepository).save(product);
    }

    @Test
    void reserveStock_insufficientStock_throwsException() {
        Product product = productWithStock(1L, 2);
        Order order = orderWithItem(1L, 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> inventoryService.reserveStock(order))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("requested 5, available 2");
    }

    @Test
    void reserveStock_productNotFound_throwsIllegalArgumentException() {
        Order order = orderWithItem(99L, 1);
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.reserveStock(order))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found: 99");
    }

    // Helpers
    private Product productWithStock(Long id, int stock) {
        Product p = new Product();
        p.setId(id);
        p.setStockQuantity(stock);
        return p;
    }

    private Order orderWithItem(Long productId, int quantity) {
        OrderItem item = new OrderItem();
        item.setProductId(productId);
        item.setQuantity(quantity);
        Order order = new Order();
        order.setTotal(BigDecimal.TEN);
        order.setItems(List.of(item));
        return order;
    }
}
```

---

## Running the Demo

```bash
# 1. Clone / create the project
git init shopease && cd shopease

# 2. Run unit tests (no DB required — pure unit tests)
mvn test -Dtest="PricingServiceTest,InventoryServiceTest"

# 3. Run all tests (H2 spins up automatically for integration tests)
mvn test

# 4. Start the application (requires a local PostgreSQL)
mvn spring-boot:run
```

Expected test output:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 (PricingServiceTest)
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 (InventoryServiceTest)
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 (OrderControllerIntegrationTest)
[INFO] BUILD SUCCESS
```

---

## Copilot Prompt Cheat Sheet for This Demo

| Goal | Prompt |
|---|---|
| Repo-wide impact analysis | `@workspace Which classes use the Order.total field and what breaks if I add discountedTotal?` |
| Multi-file refactoring | `@workspace Extract IPricingService interface from PricingService and update all injection points` |
| Unit test generation | `Generate JUnit 5 tests for PricingService.calculateDiscount() covering all branches` |
| Integration test | `Generate a @SpringBootTest integration test for POST /orders using H2 and MockMvc` |
| Javadoc | `Add Javadoc to all public methods in OrderService.java` |
| Sequence diagram | `Generate a Mermaid sequence diagram for the placeOrder flow` |
| Staged planning | `Plan the staged implementation of an inventory reservation feature in 5 stages` |
| Error handling | `Add exception handling for InsufficientStockException in OrderController with a 409 response` |

---

## Key Takeaways from the Demo

| Module 1 Concept | Where You Saw It in ShopEase |
|---|---|
| Repository-wide context | Copilot traced all usages of `Order.total` without opening individual files |
| Multi-file refactoring | Interface extraction updated 3 files in one Copilot action |
| Test generation | Full unit + integration test suites generated from a single prompt |
| Documentation generation | Javadoc and Mermaid sequence diagram produced automatically |
| Staged implementation | Inventory feature delivered across 4 isolated, reviewable stages |
