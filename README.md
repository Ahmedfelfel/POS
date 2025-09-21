<h1 align="center">💳 POS (Point Of Sale)</h1>
<p align="center">
  <i>Console-based sales & inventory system powered by Java & Hibernate</i><br>
  <b>Compact • Structured • Real-world Ready</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-23-orange?logo=java" />
  <img src="https://img.shields.io/badge/Hibernate-JPA-blue?logo=hibernate" />
  <img src="https://img.shields.io/badge/PostgreSQL-DB-336791?logo=postgresql" />
  <img src="https://img.shields.io/badge/License-MIT-green" />
</p>

---

## ✨ Overview

**POS (Point Of Sale)** is a **console-based sales and inventory management system** built with **Java, JPA/Hibernate, and PostgreSQL**.  
It provides a structured menu-driven user interface, clean persistence layer, and persistent purchase history with invoices.  
The project is designed as both a **functional app** and a **backend engineering showcase**.

---

## 🚀 Features

- 📦 **Manage categories & products** (CRUD operations)
- 🗂️ **Inventory inspection & editing** through interactive menus
- 🛒 **Selling flow** with in-memory basket and stock validation
- 🧾 **Checkout with invoice printing** (timestamped, formatted tables)
- 🗃️ **Persistent purchase history** stored in PostgreSQL
- 🔐 **Secure DB config** via `config.properties` (excluded from Git)
- 🛠️ **Maven-powered build system** for easy build/run

---

## 🧰 Tech Stack

| Tool           | Purpose                           |
|----------------|-----------------------------------|
| Java 23        | Core language                     |
| Hibernate JPA  | ORM & persistence                 |
| PostgreSQL     | Relational database               |
| Maven          | Build & dependency management     |
| IntelliJ IDEA  | Development environment           |

---

## 📁 Project Structure

```bash
📦 pos-system
 ┣ 📄 pom.xml                # Maven build file
 ┣ 📄 .gitignore             # Git ignored files
 ┣ 📂 src/main/java/com/felfel/pos/
 ┃ ┣ 📄 Main.java            # Entry point
 ┃ ┣ 📂 entity/              # JPA entities
 ┃ ┃ ┣ Category.java
 ┃ ┃ ┣ Product.java
 ┃ ┃ ┗ Purchase.java
 ┃ ┣ 📂 dao/                 # Data Access Objects
 ┃ ┃ ┣ CategoryDao.java
 ┃ ┃ ┣ ProductDao.java
 ┃ ┃ ┗ PurchaseDao.java
 ┃ ┣ 📂 service/             # Application logic
 ┃ ┃ ┣ MenuService.java
 ┃ ┃ ┣ InventoryService.java
 ┃ ┃ ┗ BasketService.java
 ┃ ┣ 📂 util/                # Helpers
 ┃ ┃ ┣ HibernateUtil.java
 ┃ ┃ ┗ TablePrinter.java
 ┣ 📂 src/main/resources/
 ┃ ┣ 📄 hibernate.cfg.xml    # Hibernate config (with placeholders)
 ┃ ┗ 📄 config.properties    # DB credentials (gitignored)
 ┗ 📄 README.md
⚙️ Database & Config

Database connection settings are stored in src/main/resources/config.properties
(excluded from Git via .gitignore for security).

db.properties example:

db.url=jdbc:postgresql://localhost:5432/pos
db.user=your_username
db.password=your_password


hibernate.cfg.xml contains placeholders (${db.url}, ${db.user}, ${db.password}) that are replaced at runtime by HibernateUtil.

🛠️ Setup Instructions

1️⃣ Clone the repo

git clone https://github.com/your-username/pos-system.git
cd pos-system


2️⃣ Create the PostgreSQL database

CREATE DATABASE posdb;


3️⃣ Edit config.properties (excluded from Git)

db.url=jdbc:postgresql://localhost:5432/posdb
db.user=postgres
db.password=secret


4️⃣ Build & Run

mvn clean package
java -jar target/pos-app.jar

👥 Roles & Flows
🛒 Selling

Browse categories → pick products → add to basket

View/modify basket → checkout

Prints invoice with total & timestamp, saves purchase in DB

📦 Inventory

View categories/products

Add, update, delete categories & products

🧾 Purchases

View purchase history (date + total)

🎨 Console UI

Emojis & Icons:
📦 Categories, 🛒 Basket, 🧾 Invoice, ⚠️ Warnings, ✔️ Success

Tables (via TablePrinter): fixed-width, aligned columns

Mixed LTR/RTL support for Arabic/English names

Example Invoice:

🧾 محتويات السلة:
-----------------------------------------
ID   Name           Price     Quantity
1    Cola           12.50     2
-----------------------------------------
💰 الإجمالي: 25.00
🕒 التاريخ: 20-09-2025 21:45:10
✔️ تم حفظ العملية بنجاح

🧠 Design Principles

Encapsulation: Entities separated from services

Layered Architecture: DAO ↔ Service ↔ Util

Persistence: Hibernate ORM with PostgreSQL backend

Security: DB credentials outside codebase

Maintainability: TablePrinter abstraction for consistent UI

Extensibility: Ready for a future REST API (Spring Boot)

📜 License

Licensed under the MIT License.
Free to use, modify, and distribute with attribution.

🙋‍♂️ Author

Ahmed Felfel
Backend Developer | Java & Database Enthusiast
📧 Email: ahmedhfelfel@gmail.com

📍 Hurghada, Egypt