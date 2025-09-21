# Console POS (Point-Of-Sale) System

Author: **Ahmed Hassan Felfel**  
Email: **ahmedhfelfel@gmail.com**

---

## 1. High-Level Overview

This project is a **console-based POS (Point-Of-Sale)** application built in Java.  
It enables:

- **Selling flow** — browse categories, select products, add to basket, checkout, print invoice, record purchase.
- **Inventory management** — add, update, delete categories and products.
- **Purchase history** — list all past purchases stored in the database.

**Technology stack:**

- Java (console application)
- Maven (build tool)
- JPA/Hibernate (ORM for persistence)
- PostgreSQL (assumed database)
- Console UI (tables, simple styling, emojis, LTR/RTL text support)

---

## 2. Project Structure and Responsibilities

src/main/java/com/felfel/pos
│
├── entity # JPA entities (Category, Product, Purchase)
├── dao # DAOs for persistence (CRUD, queries)
├── service # Application logic and CLI menu flows
├── util # Helpers (Hibernate setup, table printing)
│
└── Main.java # Application entry point

markdown
Copy code

- **`com.felfel.pos.entity`** — defines JPA entity classes (`Category`, `Product`, `Purchase`).
- **`com.felfel.pos.dao`** — DAO classes that handle CRUD and queries.
- **`com.felfel.pos.service`** — CLI services: menu, inventory, basket, selling flow.
- **`com.felfel.pos.util`** — helpers such as `HibernateUtil` (SessionFactory) and `TablePrinter` (console formatting).
- **`src/main/resources`** — configuration files (`hibernate.cfg.xml`, DB properties).

---

## 3. Key Files and Their Roles

- **`src/main/java/com/felfel/pos/Main.java`**  
  Entry point. Creates services and initializes shared `Scanner`.

- **`src/main/java/com/felfel/pos/service/MenuService.java`**  
  Orchestrates top-level CLI menus (Sell, Inventory, Purchases, Exit).

- **`src/main/java/com/felfel/pos/service/InventoryService.java`**  
  Provides menus for category/product listing, adding, updating, and deleting.

- **`src/main/java/com/felfel/pos/service/BasketService.java`**  
  In-memory basket management: add/remove products, checkout, print invoice.

- **`src/main/java/com/felfel/pos/dao/CategoryDao.java`**,  
  **`src/main/java/com/felfel/pos/dao/ProductDao.java`**,  
  **`src/main/java/com/felfel/pos/dao/PurchaseDao.java`**  
  DAO classes for CRUD and entity queries.

- **`src/main/java/com/felfel/pos/entity/Category.java`**,  
  **`src/main/java/com/felfel/pos/entity/Product.java`**,  
  **`src/main/java/com/felfel/pos/entity/Purchase.java`**  
  JPA entity model.

- **`src/main/java/com/felfel/pos/util/HibernateUtil.java`**  
  Builds `SessionFactory`, reads DB properties from config.

- **`src/main/java/com/felfel/pos/util/TablePrinter.java`**  
  Renders console tables with LTR/RTL helpers.

- **`src/main/resources/hibernate.cfg.xml`**  
  Hibernate configuration file.

- **`README.md`**  
  Project overview and quick start guide.

---

## 4. Data Model Summary

- **Category**
    - `id` (PK)
    - `name`

- **Product**
    - `id` (PK)
    - `name`
    - `price`
    - `quantity`
    - `category` (many-to-one `Category`)

- **Purchase**
    - `id` (PK)
    - `total`
    - `timestamp`

**Relationships:**

- A **Category** can contain many **Products**.
- A **Product** belongs to one **Category**.
- A **Purchase** records the result of checkout (basket total, timestamp).

---

## 5. Persistence & DAOs

- **Configuration:**  
  Hibernate is configured via `src/main/resources/hibernate.cfg.xml`.  
  `HibernateUtil` builds a `SessionFactory` on startup.

- **DAOs:**  
  Each entity has a DAO (`CategoryDao`, `ProductDao`, `PurchaseDao`).  
  Typical methods: `add`, `update`, `delete`, `getById`, `listAll`.

- **Transactions:**  
  Each DAO method wraps persistence logic in `beginTransaction → commit`  
  (with rollback on failure).

---

## 6. CLI Behavior & User Flows

- **Main Menu options:**
    1. Sell
    2. Inventory
    3. Purchases
    4. Exit

- **Selling flow:**
    - Select category → list products → add to basket → view basket.
    - Basket can be modified (remove items).
    - Checkout: prints invoice, saves `Purchase` in DB.

- **Inventory flow:**
    - List categories/products.
    - Add/update/delete categories.
    - Add/update/delete products.

- **Purchase history:**
    - Fetches all `Purchase` records from DB.
    - Displays total + timestamp in formatted table.

---

## 7. Console UI Details

- **`TablePrinter` responsibilities:**
    - Calculate column widths dynamically.
    - Handle LTR/RTL text alignment.
    - Truncate text safely if too long.
    - Render dividers and rows.

- **Styling:**
    - Simple ASCII/Unicode tables.
    - Emojis and ANSI markers for readability.

- **Input:**
    - Shared `Scanner` object, passed across services.

---

## 8. Build & Run

- **Build:**
  ```bash
  mvn clean package
Run in IDE:
Execute Main.main() directly.

Run packaged JAR:

bash
Copy code
java -jar target/<artifact>.jar
Configuration:

Database connection properties are in
src/main/resources/hibernate.cfg.xml.

Loaded at startup by HibernateUtil.

9. Example Outputs
   Category listing:

pgsql
Copy code
┌─────┬─────────────┐
│ ID  │ Name        │
├─────┼─────────────┤
│ 1   │ 🍎 Fruits    │
│ 2   │ 🥛 Dairy     │
└─────┴─────────────┘
Basket view:

yaml
Copy code
🛒 Basket:
┌─────┬───────────────┬─────────┐
│ ID  │ Product       │ Price   │
├─────┼───────────────┼─────────┤
│ 3   │ Milk          │ 15.00   │
│ 5   │ Apple         │ 10.00   │
└─────┴───────────────┴─────────┘
Total: 25.00
Invoice:

yaml
Copy code
✅ Purchase Complete
Total: 25.00
Timestamp: 2025-09-20 21:15
