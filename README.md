# 👕 ROAP — ERP for a clothing company

Web **ERP** for a clothing company, built with **Spring Boot**, **Thymeleaf** and **MySQL**. It covers user and module management, customer orders (with shipments and returns) and supplier orders for garments, with role-based access for each department.

<p>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3.5" />
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security" />
  <img src="https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white" alt="Thymeleaf" />
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
</p>

> Team school project (2023), updated in 2026.

---

## ✨ Modules

| Module | What it does | Who can use it |
|---|---|---|
| 👥 **Users & modules** | Create, edit and delete users (BCrypt passwords) and enable ERP modules | Administrator |
| 📦 **Orders** (*Pedidos*) | Customers, orders with products, shipments and returns. Stock is checked and updated automatically | Administrator, Orders staff |
| 📊 **Inventory** | Stock of every garment with search and filters, low-stock alerts, stock-in/stock-out with a reason, and a full movement history | Administrator, Orders staff |
| 🧵 **Supplier orders** (*Encargos*) | Place orders with suppliers and track them | Administrator |
| 🏭 **Supplier area** | Garments (*prendas*) and categories catalogue, and checking the orders received | Administrator, Supplier |

The home page only shows the modules that the logged-in user's role can open.

## 📸 Screenshots

| Home | Orders |
|---|---|
| ![Home: each module is a garment tag](docs/inicio.png) | ![Customer orders](docs/pedidos.png) |
| **Inventory** | **New order** |
| ![Inventory with stock movements](docs/inventario.png) | ![New order form](docs/nuevo-pedido.png) |

<img src="docs/login.png" width="66%" alt="Login"> <img src="docs/movil.png" width="22%" alt="Home on a phone">

*Example data.*

## 👤 Users and roles

People log in with their **DNI**. Nobody signs up on their own: an administrator creates each account in *Usuarios → Nuevo usuario* and chooses its role.

| Role | What they can open |
|---|---|
| **Administrator** (1) | Everything, including users, modules and supplier orders |
| **Supplier** (2) | Garments, categories and the orders they receive |
| **Sales** (3, *Vendedor*) | Customers, orders, shipments, returns and inventory |

The first administrator is created when the app starts with an empty database (see *Run it locally*).

## 🔐 Security

- Login form with Spring Security. Users are looked up by **DNI** and passwords are checked against a **BCrypt** hash.
- Role-based authorization: `1` Administrator, `2` Supplier, `3` Orders staff.
- Anyone who isn't logged in only reaches the login and password-recovery pages. Everything else redirects to the login, and pages outside your role show a 403 page.
- **CSRF protection** on every form. Deleting is always a confirmed `POST`, never a link.
- Database credentials come from **environment variables**, not from the code.
- **Password recovery:** users request a new password with their DNI, and the request shows up for the administrator in *User management*, who assigns a new one. The page shows the same message whether the DNI exists or not, so it doesn't reveal which users are registered.

## 🛠️ Tech stack

- **Backend:** Java 17, Spring Boot 3.5 (Web, Data JPA, Security, Validation), Lombok
- **Frontend:** Thymeleaf templates with shared fragments and a custom responsive stylesheet (no CSS framework)
- **Database:** MySQL 8 with Hibernate
- **Tests:** JUnit 5, Mockito and MockMvc on an in-memory H2 database

## 📁 Project structure

```
src/main/java/cat/copernic/roap/
├── models/              JPA entities (Usuario, Cliente, Pedidos, Envio, Devolucion, Encargo, Prenda, Categorias…)
├── DAO/                 Spring Data repositories
├── ERP/                 Login, users and modules (controllers + services)
├── Pedidos/             Orders, customers, shipments and returns
├── Encargos/            Supplier orders, garments and categories
├── Inventario/          Stock, low-stock alerts and stock movements
├── WebApplication.java  Spring Security configuration (authentication + roles)
└── UsuarioAuth.java     Loads users from the database for login
src/main/resources/
├── templates/           Thymeleaf views by module
└── static/              CSS and images
```

## 🚀 Run it locally

Requirements: **JDK 17+**, **Maven** and **MySQL 8**.

1. Create the database:
   - **New install:** `mysql -u root -p < src/main/resources/db/esquema.sql` creates the `ERP` database, its tables and the modules.
   - **You already have it from 2023:** run `src/main/resources/db/migracion-2026.sql` on it (it adds the inventory and password-request tables).
2. Set the connection through environment variables (the defaults are in brackets):

   | Variable | Default |
   |---|---|
   | `DB_URL` | `jdbc:mysql://localhost:3306/ERP?...` |
   | `DB_USER` | `root` |
   | `DB_PASSWORD` | *(empty)* |
   | `ADMIN_DNI`, `ADMIN_PASSWORD` | *(empty)* — only used to create the first administrator |

3. Start the app. The first time, choose the administrator's DNI and password:

   ```bash
   ADMIN_DNI=12345678Z ADMIN_PASSWORD=choose-one mvn spring-boot:run
   ```

   In PowerShell:

   ```powershell
   $env:ADMIN_DNI="12345678Z"; $env:ADMIN_PASSWORD="choose-one"; mvn spring-boot:run
   ```

   After that, `mvn spring-boot:run` is enough.

4. Open http://localhost:8080/login.

File names contain `ñ`, so build with a UTF-8 locale (on Linux, `LC_ALL=C.UTF-8`).

`mvn test` doesn't need MySQL. It opens every page and checks permissions, stock, orders, returns and shipments.

To see the SQL queries in the console, set `LOG_SQL=DEBUG` (and `LOG_SQL_PARAMS=TRACE` for their values).

## 🔄 2026 update

- Moved the source code out of the zip file and into the repository
- Upgraded from Spring Boot 3.0 to **3.5**, with Spring Security's current configuration style
- **Security fix:** a catch-all `/**` rule left most pages, including user creation, open to anyone who wasn't logged in. Access is now checked per role on every route.
- Database password moved out of `application.properties` into environment variables
- Merged the duplicated `Templates/` and `templates/` folders: the 403 page and some templates couldn't be found on Linux or inside the jar
- Fixed file names with a broken `ñ` (`A#U00f1adir…` → `Añadir…`)
- Replaced `webjars-locator` with `webjars-locator-lite` and removed unused dependencies
- **Finished what was left unfinished:**
  - New **Inventory** module (the menu button existed but led nowhere)
  - **Password recovery** (the form didn't submit anywhere)
  - Orders now save their product lines, can't push stock below zero, record the real seller (it was a fixed test DNI), and only adjust the difference when edited. Deleting an order returns its units to stock.
  - Editing a user no longer breaks their password (it was being hashed twice), and the old screen that always loaded a test user now redirects to the user list
  - The "Select" button on the customer list opens a new order for that customer
  - The header shows the right buttons on every page

### Second round of fixes

- **New interface:** side menu by role, readable tables and forms, works on phones, and modules shown as garment tags
- **Returns:** editing one always failed, and each edit would have added all its units to stock again. Now only the difference is adjusted, and it shows in the stock history.
- **Shipments:** editing one failed because the browser sends the time as `HH:mm`.
- **Garments:** editing a garment created a duplicate instead of changing it.
- **Orders:** the edit form now starts with the current garment, quantity and status, so saving doesn't change them by accident. The seller is identified by DNI, so two users with the same name no longer get mixed up.
- **Database:** the 2026 migration created two tables with names that the app couldn't find. There is also a complete schema for new installs.
- Some category and supplier pages didn't open on Linux or inside the jar (upper/lower case in template names)
- Postal codes starting with 0 (Barcelona, for example) are accepted
- Garment types and categories with fewer than 5 letters (*Lana*, *Seda*) are accepted, and lists show the customer's name, not just the DNI
- The login hides the password and says when it is wrong, and the table search boxes work
- SQL parameters, which included personal data, are no longer written to the log

## 🔗 Links

- 🦊 [Original team repository (GitLab)](https://git.copernic.cat/roap/roap)
