# Inventory Management System

> A layered, console-based inventory management application built with Java 25, Maven, and JUnit 5.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-1.18.48-red)
![Tests](https://img.shields.io/badge/Tests-109%20passing-brightgreen)

A portfolio-grade Java application that simulates real-world inventory operations, including product catalog management, stock movement tracking, inventory monitoring, and business reporting.

Built with an emphasis on **object-oriented design, layered architecture, constructor-based dependency injection, reusable specifications, and service-layer testing**.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Usage Walkthrough](#usage-walkthrough)
- [Project Structure](#project-structure)
- [Domain Model](#domain-model)
- [Business Rules](#business-rules)
- [Engineering Highlights](#engineering-highlights)
- [Testing](#testing)
- [Roadmap](#roadmap)
- [Author](#author)

---

## Overview

Managing inventory manually can lead to inaccurate stock quantities, missed reorder thresholds, and a lack of accountability when stock changes.

The **Inventory Management System** provides a structured command-line solution for managing products and monitoring inventory activity.

The application allows users to:

- Manage products through a complete CRUD lifecycle.
- Track stock additions and reductions through automatically generated movement records.
- Identify low-stock and out-of-stock products.
- Search, filter, and sort products and stock movement records.
- Generate inventory reports and category-based summaries.

The project is intentionally built without a framework or database. Instead, it focuses on developing a solid understanding of Java fundamentals, object-oriented programming, application layering, reusable business logic, and unit testing.

**Persistence:** Data is stored in memory using `HashMap`-backed repositories. All products and stock movement records are lost when the application terminates.

---

## Features

### 1. Product Management

- Complete CRUD operations (Create, Read, Update, Delete).
- Automatically generated, collision-safe product SKUs.
- Product classification across seven categories.
- Monetary values handled using `BigDecimal`.
- Configurable reorder thresholds for individual products.
- Filter products by category, low-stock status, and out-of-stock status.
- Sort products by name, price, quantity, and creation date.
- Support for ascending and descending sort orders.
- Duplicate product name prevention within the same category.

### 2. Stock Movement Tracking

- Automatically record every stock quantity change.
- Support for `STOCK_IN` and `STOCK_OUT` movement types.
- Sequential movement identifiers (e.g., `MVNT-00001`).
- View movement history by product SKU.
- Filter movements by movement type and date range.
- Sort movement records chronologically.
- Automatically determine movement direction when product quantity is updated.
- Prevent stock reductions that would result in negative inventory.

### 3. Inventory Reporting

Generate useful inventory summaries and aggregations:

| Report                      | Description                                            |
| --------------------------- | ------------------------------------------------------ |
| Total Inventory Value       | Sum of product price multiplied by available quantity. |
| Total Product Count         | Number of registered products.                         |
| Total Stock Quantity        | Combined stock quantity across all products.           |
| Product Count by Category   | Number of products grouped by category.                |
| Inventory Value by Category | Total inventory value grouped by category.             |

### 4. Validation and Exception Handling

- Centralized validation utilities for reusable validation rules.
- Product-specific validation for creation and updates.
- Domain-specific exceptions for business rule violations.
- Guard clauses for invalid prices, quantities, and reorder thresholds.
- Friendly CLI error messages without unnecessarily terminating the application.

---

## Architecture

The application follows a **layered architecture** with a manually configured composition root.

Each layer has a distinct responsibility, keeping presentation logic separate from business operations and data storage.

```text
┌──────────────────────────────────────────────────────┐
│                    PRESENTATION                      │
│                                                      │
│  Main → InventoryManagementApplication → UI Menus    │
│                 MainMenu                              │
│                 ProductMenu                           │
│                 StockMovementMenu                     │
└──────────────────────────┬───────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────┐
│                      SERVICE                         │
│                                                      │
│  ProductService          StockMovementService        │
│                                                      │
│  Business rules, operations, orchestration,          │
│  inventory reporting, and stock movement tracking    │
└──────────────────────────┬───────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────┐
│                     REPOSITORY                       │
│                                                      │
│  ProductRepository       StockMovementRepository     │
│                                                      │
│              In-memory HashMap storage               │
└──────────────────────────┬───────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────┐
│                       DOMAIN                         │
│                                                      │
│  Product, StockMovement, Enums, and DTOs             │
│                                                      │
│  Domain models, validation, and reusable rules       │
└──────────────────────────────────────────────────────┘
```

### Layer Responsibilities

| Layer        | Responsibility                                                                                |
| ------------ | --------------------------------------------------------------------------------------------- |
| Presentation | Handles user input, menu navigation, and console output.                                      |
| Service      | Executes business operations, enforces business rules, and coordinates application workflows. |
| Repository   | Abstracts data storage and provides product and movement retrieval operations.                |
| Domain       | Contains application models, enums, and data structures representing the inventory domain.    |

Additional packages such as `validation`, `specification`, `sorting`, `util`, and `exception` provide reusable functionality without unnecessarily increasing service-layer responsibilities.

The `InventoryManagementApplication` acts as the **composition root**, creating and injecting dependencies through constructors.

---

## Tech Stack

| Technology   | Purpose                                      |
| ------------ | -------------------------------------------- |
| Java 25      | Core language and standard library           |
| Maven        | Build automation and dependency management   |
| JUnit 5      | Unit testing and parameterized tests         |
| Lombok       | Reducing boilerplate through annotations     |
| Java Streams | Filtering, mapping, sorting, and aggregation |
| BigDecimal   | Precise monetary calculations                |
| HashMap      | In-memory repository storage                 |

The application has no external runtime dependencies and relies on the Java Development Kit when executed.

---

## Getting Started

### Prerequisites

- JDK 25 or newer
- Apache Maven 3.8 or newer

Verify your installations:

```bash
java -version
mvn -v
```

### 1. Clone the Repository

```bash
git clone https://github.com/doj0/inventory-management-system.git
cd inventory-management-system
```

### 2. Compile the Project

```bash
mvn clean compile
```

### 3. Run the Application

```bash
java -cp target/classes com.doj0.Main
```

Alternatively, package the project first:

```bash
mvn clean package
java -cp target/classes com.doj0.Main
```

**Note:** The generated JAR does not currently contain an executable `Main-Class` manifest. The commands above execute the compiled application directly.

### 4. Run Tests

```bash
mvn test
```

To execute a specific test class:

```bash
mvn -Dtest=ProductServiceTest test
```

---

## Usage Walkthrough

When the application starts, the main menu is displayed:

```text
=== Inventory Management System ===
1. Product Management
2. Stock Movement Management
3. Inventory Reports
0. Exit
```

### Creating a Product

Navigate to **Product Management → Create Product**.

Example input:

```text
Product name: Wireless Mouse
Description (optional): Ergonomic 2.4GHz mouse
Price: 24.99
Initial quantity: 50
Reorder threshold: 10

Categories:
1. ELECTRONICS
...

Select category: 1
```

The application generates a SKU and stores the product in the repository.

```text
Product created successfully.

SKU          Name             Category       Price    Qty
WIRE-MOUS-   Wireless Mouse   ELECTRONICS    24.99     50
```

### Adjusting Stock

Users can add or reduce product quantities through the Product Management menu.

- **Add Stock:** Increases available quantity and creates a `STOCK_IN` movement.
- **Reduce Stock:** Decreases available quantity and creates a `STOCK_OUT` movement.

Attempting to reduce stock below zero results in an `InsufficientStockException`.

### Reviewing Stock Movement History

Navigate to **Stock Movement Management → View All Movements**.

Example output:

```text
ID           Product SKU     Type        Qty   Timestamp
MVNT-00001   WIRE-MOUS-      STOCK_IN     50   2026-12-04T10:15:22
MVNT-00002   WIRE-MOUS-      STOCK_OUT     5   2026-12-04T10:16:03
```

Each record provides an audit trail of inventory quantity changes.

### Menu Reference

<details>
<summary><strong>Product Management</strong></summary>

| #   | Action                           |
| --- | -------------------------------- |
| 1   | View all products (newest first) |
| 2   | View product by SKU              |
| 3   | Create product                   |
| 4   | Update product                   |
| 5   | Delete product                   |
| 6   | Add stock quantity               |
| 7   | Reduce stock quantity            |
| 8   | View low-stock products          |
| 9   | View out-of-stock products       |
| 10  | View products by category        |
| 11  | View sorted products             |
| 0   | Back                             |

</details>

<details>
<summary><strong>Stock Movement Management</strong></summary>

| #   | Action                              |
| --- | ----------------------------------- |
| 1   | View all movements                  |
| 2   | View movement by ID                 |
| 3   | View movement history by SKU        |
| 4   | View movements from the past N days |
| 5   | View movements by type              |
| 6   | View movements sorted by timestamp  |
| 0   | Back                                |

</details>

<details>
<summary><strong>Inventory Reports</strong></summary>

| #   | Action                      |
| --- | --------------------------- |
| 1   | Total inventory value       |
| 2   | Product count               |
| 3   | Total stock quantity        |
| 4   | Product count by category   |
| 5   | Inventory value by category |
| 0   | Back                        |

</details>

---

## Project Structure

```text
inventory-management-system/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/doj0/
    │   ├── Main.java
    │   ├── application/
    │   │   └── InventoryManagementApplication.java
    │   ├── ui/
    │   │   ├── MainMenu.java
    │   │   ├── ProductMenu.java
    │   │   └── StockMovementMenu.java
    │   ├── service/
    │   │   ├── ProductService.java
    │   │   └── StockMovementService.java
    │   ├── repository/
    │   │   ├── ProductRepository.java
    │   │   └── StockMovementRepository.java
    │   ├── domain/
    │   │   ├── model/
    │   │   │   ├── Product.java
    │   │   │   └── StockMovement.java
    │   │   └── enums/
    │   │       ├── ProductCategory.java
    │   │       ├── StockMovementType.java
    │   │       └── SortOrder.java
    │   ├── dto/input/
    │   │   ├── CreateProductInputDto.java
    │   │   ├── UpdateProductInputDto.java
    │   │   └── CreateMovementDto.java
    │   ├── validation/
    │   │   ├── Validator.java
    │   │   └── ProductValidator.java
    │   ├── specification/
    │   │   ├── ProductSpecification.java
    │   │   └── StockMovementSpecification.java
    │   ├── sorting/
    │   │   ├── ProductSorter.java
    │   │   └── StockMovementSorter.java
    │   ├── util/
    │   │   ├── SkuGenerator.java
    │   │   └── Sorter.java
    │   └── exception/
    │       ├── DuplicateProductException.java
    │       ├── InsufficientStockException.java
    │       ├── ProductNotFoundException.java
    │       └── StockMovementNotFoundException.java
    └── test/java/com/doj0/service/
        ├── ProductServiceTest.java
        └── StockMovementServiceTest.java
```

---

## Domain Model

### Product

Represents an inventory item managed by the application.

| Attribute          | Type            | Description                                        |
| ------------------ | --------------- | -------------------------------------------------- |
| `sku`              | String          | Automatically generated unique product identifier. |
| `name`             | String          | Product name; unique within its category.          |
| `description`      | String          | Optional product description.                      |
| `price`            | BigDecimal      | Product price; must be non-negative.               |
| `quantity`         | int             | Available stock quantity.                          |
| `reorderThreshold` | int             | Quantity threshold for low-stock detection.        |
| `category`         | ProductCategory | Product classification.                            |
| `createdAt`        | LocalDateTime   | Product creation timestamp.                        |
| `updatedAt`        | LocalDateTime   | Last modification timestamp; initially null.       |

### StockMovement

Represents an inventory quantity change associated with a product.

| Attribute    | Type              | Description                        |
| ------------ | ----------------- | ---------------------------------- |
| `movementId` | String            | Sequential movement identifier.    |
| `productSku` | String            | SKU of the associated product.     |
| `type`       | StockMovementType | `STOCK_IN` or `STOCK_OUT`.         |
| `quantity`   | int               | Quantity involved in the movement. |
| `timestamp`  | LocalDateTime     | Time the movement was recorded.    |
| `remarks`    | String            | Optional movement annotation.      |

### SKU Generation

Product SKUs are generated from their names.

The generator uses the first four characters of each word, converts them to uppercase, and joins them with hyphens. Collision handling adds a numeric suffix.

```text
"Wireless Mouse"        -> WIRE-MOUS-
"Wireless Mouse" (dup)  -> WIRE-MOUS--01
```

---

## Business Rules

The application enforces the following inventory rules:

1. **Product uniqueness:** Product names must be unique within the same category. Identical names are allowed across different categories.
2. **Non-negative values:** Product price, quantity, and reorder threshold cannot be negative.
3. **Low-stock detection:** A product is considered low stock when `quantity <= reorderThreshold`.
4. **Out-of-stock detection:** A product is out of stock when `quantity == 0`.
5. **Stock reduction:** Stock cannot be reduced below zero. Invalid reductions throw `InsufficientStockException`.
6. **Movement tracking:** Every successful stock quantity change generates a corresponding stock movement record.
7. **Quantity updates:** Updating product quantity records the difference as a stock movement rather than silently replacing the stock value.
8. **Product deletion:** Deleting a product removes it from the catalog while preserving its existing movement history.

---

## Engineering Highlights

This project focuses on applying Java fundamentals and maintainable application design.

| Concept                  | Implementation                                                                                   |
| ------------------------ | ------------------------------------------------------------------------------------------------ |
| Layered Architecture     | Separates presentation, business logic, data access, and domain responsibilities.                |
| Dependency Injection     | Uses constructor injection to provide dependencies instead of instantiating services internally. |
| Composition Root         | Centralizes application initialization and dependency wiring.                                    |
| Repository Pattern       | Encapsulates in-memory data storage and retrieval operations.                                    |
| DTO Pattern              | Separates incoming application data from domain models through dedicated input DTOs.             |
| Specification Pattern    | Uses reusable `Predicate` factories to compose product and stock movement filtering conditions.  |
| Strategy and Comparators | Encapsulates sorting behavior using reusable `Comparator` implementations.                       |
| Java Stream API          | Applies filtering, mapping, grouping, and aggregation operations.                                |
| Functional Interfaces    | Uses predicates and functional operations to make filtering and processing reusable.             |
| BigDecimal               | Handles monetary calculations without floating-point precision issues.                           |
| Custom Exceptions        | Represents application-specific errors through meaningful exception types.                       |
| Lombok                   | Reduces repetitive boilerplate through generated accessors and constructors.                     |

---

## Testing

The application uses **JUnit 5** to test its service layer, focusing on business logic, validation, and application behavior.

### Test Summary

| Test Class               |   Tests |
| ------------------------ | ------: |
| ProductServiceTest       |      85 |
| StockMovementServiceTest |      24 |
| **Total**                | **109** |

_109 passing test executions, including parameterized test cases._

### Testing Coverage

The test suite covers:

- Product creation, retrieval, updating, and deletion.
- Product validation and duplicate detection.
- SKU generation, collision handling, and whitespace handling.
- Product filtering and sorting across supported fields and sort orders.
- Stock addition and reduction operations.
- Automatic stock movement generation.
- Insufficient stock handling and invalid operations.
- Inventory reports and category-based aggregations.
- Stock movement retrieval, filtering, and chronological sorting.
- Movement ID generation.
- Empty repository and not-found scenarios.

Run the complete test suite:

```bash
mvn test
```

---

## Roadmap

Potential improvements and future extensions:

- [ ] Introduce persistent storage using JDBC and SQLite or JPA.
- [ ] Add support for capturing and editing stock movement remarks.
- [ ] Implement CSV export for inventory reports and movement history.
- [ ] Introduce a Spring Boot REST API alongside the CLI.
- [ ] Implement pagination and free-text product search.
- [ ] Package the application as an executable JAR using Maven Shade.
- [ ] Introduce concurrency-safe repository storage.
- [ ] Expand product validation with category-specific attributes, such as expiration dates for perishable goods.

---

## Author

**doj0**

A Java portfolio project focused on object-oriented programming, clean architecture, reusable business logic, and unit testing.

If you find this project useful, consider giving the repository a ⭐.

---

<p align="center">
  <sub>Built with Java 25, Maven, JUnit 5, and a focus on clean, maintainable, and testable code.</sub>
</p>
