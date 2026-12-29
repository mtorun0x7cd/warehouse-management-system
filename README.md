<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/social_preview_dark.png" />
    <source media="(prefers-color-scheme: light)" srcset="docs/social_preview_light.png" />
    <img src="docs/social_preview_light.png" alt="Warehouse Management System (WAWI)" width="880" />
  </picture>
</p>

# Warehouse Management System (WAWI)

> Multi-tier Java desktop application for catalogue browsing, customer orders, and messages to the clerk in a warehouse management domain, with role-based component activation, a 14-component modular architecture, and JPA persistence.

[![Code: no licence](https://img.shields.io/badge/Code-no%20licence-1D4ED8?style=flat)](NOTICE) [![Files of 2026: MIT](https://img.shields.io/badge/Files%20of%202026-MIT-1D4ED8?style=flat)](LICENSES/MIT.txt) [![Status: Inactive](https://img.shields.io/badge/Status-Inactive-1D4ED8?style=flat)](https://www.repostatus.org/#inactive)

> **Archived.** A record of a completed student team project, kept for reference and not developed further. See [`SECURITY.md`](SECURITY.md) for scope and known limitations.

---

## Overview

WAWI (Warenwirtschaft) is a multi-tier desktop application in which customers browse the product catalogue, place orders, and write messages to the clerk; warehouse operations and supplier deliveries exist as domain-model entities only. The system applies a layered Model-View-Controller pattern to a warehouse management domain across 14 component modules.

The application is organised around four user roles: Administrator, Customer (Kunde), Warehouse Keeper (Lagerhalter), and Clerk (Sachbearbeiter), each mapped to a dedicated GUI (presentation) and Steuerung (control) layer, backed by shared Verwaltung (data-management) and persistence components. In this archive only the Customer (Kunde) role is implemented end-to-end; the other three stacks are scaffolding (see the component table below). A central Bootloader component provides the login/logout GUI, in German and English, and the session lifecycle (role selection with a user-ID lookup, with no credential verification; the password field is present but not evaluated). A ComponentController component defines the unified `IActivateComponent` activation contract and the `CompType` role enumeration; the Bootloader's `LoginVerwaltung` drives the activation lifecycle against it.

The persistence layer uses JPA via EclipseLink 2.7.9 (the `persistence.xml` descriptor targets the JPA 2.0 schema), mapping 12 entity classes to a MySQL backend.

### Known defects

Each defect below was found by reading the sources as kept in this repository, not by running the application.

- **Three of the four roles cannot be used.** The `IActivateComponentImpl` classes of `AdminSteuerung`, `LagerhalterSteuerung` and `SachbearbeiterSteuerung` throw `UnsupportedOperationException` in each of their four methods.
- **The password is never checked.** `LoginGUI` creates the password field `jptxtPasswort`, and no code reads what is typed into it.
- **Both persistence units drop the tables.** `WAWIDBDEVPU` and `WAWIDBPRODPU` in `persistence.xml` set `eclipselink.ddl-generation` to `drop-and-create-tables`; see [Database Setup](#database-setup). The setting was added for this repository in 2026 and is not in the project's own file.
- **Prices lose their decimal places.** The entities state no scale for their amounts, so the tables made under that setting store whole numbers: 9.99 becomes 10. [Database Setup](#database-setup) gives a command that puts the decimal places back.
- **Removing a product from a new order can remove another one.** The order window `NeueBestellung` takes the chosen product out of the list on the screen, but out of the order it takes the second-to-last entry, or none if the order holds only one product. The order that is placed can therefore differ from the one shown.
- **An order can be placed without a product.** Neither the order window nor `neueBestellungAnlegen` checks that the order holds one.
- **The first customer login of each run fails.** It opens the database, which under that setting drops and creates the tables, and then looks for the user ID in `kunde`, which no code of the application fills; [Build & Run](#build--run) says what to enter.

## Context

| Dimension | Detail |
| :--- | :--- |
| **Institution** | TH Köln (Technische Hochschule Köln) |
| **Programme** | Computer Science & Engineering, B.Sc. |
| **Course** | Software-Praktikum (SWP), Software Lab |
| **Semester** | Summer 2019 |
| **Type** | Team |

The project was carried out by a student team; Mert Torun, who keeps this archive, was one of its members. The other members are not named here, because that is for each of them to decide. A member who wants to be named, objects to the publication or wants a part removed can write to Mert Torun; the [Contact](https://mtorun0x7cd.com/contact) page of his website says how. The components `Bootloader`, `ComponentController` and `WAWIDBModel` were supplied by the organisers of the course; [`NOTICE`](NOTICE) says where that is recorded.

## Features

- **Role-based module architecture**: four user roles (Admin, Kunde, Lagerhalter, Sachbearbeiter) with a GUI and a control component each; only the Kunde stack is implemented end-to-end in this archive
- **Component-based activation**: a login activates the control component of the chosen role through the `IActivateComponent` interface
- **Customer orders**: customers place an order from the active products, list their orders with the status of each, and cancel a new one
- **Warehouse and supplier domain model**: stock movements, storage locations, and inbound deliveries with line-item granularity (Lagerverkehr, Lager, Lagerort, Einlieferung, Lieferant, Lieferposition) are modelled as JPA entities; the control layer maps only `Lager` and `Lagerort`, as the storage place of a product, and no window shows them
- **Customer messages**: customers write to the clerk, and list, read and delete their messages; replies by the clerk are not implemented
- **Dual persistence units**: two `RESOURCE_LOCAL` units (`WAWIDBDEVPU`, `WAWIDBPRODPU`) that differ in name only; `IDatabase` can switch between them, and the application uses the first
- **Internationalisation (i18n)**: the login window in German and English, through `Bundle_de_DE.properties` and `Bundle.properties`; the customer windows are in German
- **Swing GUI with data binding**: Beans Binding connects the role, the user ID and the icons of the login window to their data
- **JUnit tests**: four JUnit classes test components of the Customer role (`KundeVerwaltung`, `BestellungVerwaltungK`, and the activation in `KundeSteuerung`)

## Architecture

### Layered MVC Pattern

The system is organised in four architectural layers:

```text
┌─────────────────────────────────────────────────────┐
│                   Presentation (GUI)                │
│         Swing-based role-specific interfaces        │
├─────────────────────────────────────────────────────┤
│               Business Logic (Steuerung)            │
│    Boundary classes, enums, service interfaces      │
├─────────────────────────────────────────────────────┤
│              Data Management (Verwaltung)           │
│         CRUD operations, domain services            │
├─────────────────────────────────────────────────────┤
│              Persistence (WAWIDBModel)              │
│      JPA entities, EntityManager, named queries     │
└─────────────────────────────────────────────────────┘
                         │
                    ┌────┴────┐
                    │  MySQL  │
                    └─────────┘
```

#### Tier Architecture Flowchart

```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'primaryColor': '#EFF6FF', 'edgeColor': '#2563EB', 'primaryBorderColor': '#2563EB', 'lineColor': '#2563EB', 'textColor': '#0F172A' }}}%%
graph TD
    View[Swing GUI View] --> Controller[Controller / Steuerung]
    Controller --> Service[Service Layer / Verwaltung]
    Service --> Persistence[JPA Persistence / WAWIDBModel]
    Persistence --> DB[(MySQL Database)]
```

### 14-Component Architecture

The system comprises 14 components: four presentation (GUI), four control (Steuerung), three data-management (Verwaltung), and three cross-cutting components. Each role maps to a vertical slice through the role-specific layers.

| Layer | Admin | Kunde (Customer) | Lagerhalter (Warehouse Keeper) | Sachbearbeiter (Clerk) |
| ------- | ------- | ------------------- | ------------------------- | ------------------------ |
| **GUI** | AdminGUI | KundeGUI | LagerhalterGUI | SachbearbeiterGUI |
| **Steuerung** | AdminSteuerung | KundeSteuerung | LagerhalterSteuerung | SachbearbeiterSteuerung |
| **Verwaltung** | none | KundeVerwaltung, BestellungVerwaltungK | none | BestellungVerwaltungS |

Only the **Kunde (Customer)** role is implemented end-to-end. The Admin, Lagerhalter, and Sachbearbeiter stacks are scaffolding: their `IActivateComponent` control implementations throw `UnsupportedOperationException` and their GUI frames are empty placeholders, so logging in under those roles is non-functional in this archive.

**Cross-cutting components,** supplied by the organisers of the course:

| Component | Purpose |
| ----------- | --------- |
| **WAWIDBModel** | JPA entity model with 12 entities (Bestellung, Kunde, Produkt, Lager, Nachricht, etc.), persistence units, and database access layer |
| **Bootloader** | User-ID login/logout GUI (no credential verification), session lifecycle, i18n resource bundles |
| **ComponentController** | Activation contract (`IActivateComponent`) and role enumeration (`CompType`) shared by all role components |

### Data Model

The JPA persistence layer maps 12 entity classes to MySQL:

- **Bestellung** / **Bestellungsposition**: Orders and line items
- **Kunde**: Customer accounts
- **Produkt** / **Kategorie**: Product catalogue with categories
- **Lager** / **Lagerort** / **Lagerverkehr**: Warehouse locations and stock movements
- **Lieferant** / **Lieferposition** / **Einlieferung**: Supplier deliveries
- **Nachricht**: Messages between customers and the clerk

#### Entity-Relationship Diagram (ERD)

```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'primaryColor': '#EFF6FF', 'edgeColor': '#2563EB', 'primaryBorderColor': '#2563EB', 'lineColor': '#2563EB', 'textColor': '#0F172A' }}}%%
erDiagram
    Kunde ||--o{ Bestellung : places
    Kunde ||--o{ Nachricht : sends
    Bestellung ||--|{ Bestellungsposition : contains
    Produkt ||--o{ Bestellungsposition : ordered_in
    Lieferant ||--o{ Einlieferung : supplies
    Einlieferung ||--|{ Lieferposition : contains
    Produkt ||--o{ Lieferposition : delivered_in
    Kategorie ||--o{ Produkt : classifies
    Lager ||--|{ Lagerort : holds
    Lagerort ||--o{ Produkt : stores
    Bestellung ||--o{ Lagerverkehr : triggers
    Einlieferung ||--o{ Lagerverkehr : triggers
    Lager ||--o{ Lagerverkehr : records
```

## Tech Stack

| Category | Technologies |
| ---------- | ------------- |
| Language | Java 11 |
| Build | Maven (assembly plugin, executable fat JAR) |
| GUI Framework | Java Swing, Beans Binding |
| ORM | JPA 2.0 (persistence.xml) / EclipseLink 2.7.9 |
| Database | MySQL 8.0 |
| Connector | MySQL Connector/J 8.4.0 |
| Testing | JUnit 4 |
| Architecture | Multi-tier MVC, component-based |

## Project Structure

```text
warehouse-management-system/
├── src/
│   ├── AdminGUI/                  # Admin role presentation layer
│   ├── AdminSteuerung/            # Admin role business logic
│   ├── BestellungVerwaltungK/     # Customer order data management
│   ├── BestellungVerwaltungS/     # Clerk data management: list of active products
│   ├── Bootloader/                # Login/session GUI & application entry point
│   ├── ComponentController/       # Activation contract & role enumeration
│   ├── KundeGUI/                  # Customer role presentation layer
│   ├── KundeSteuerung/            # Customer role business logic
│   ├── KundeVerwaltung/           # Customer CRUD data management
│   ├── LagerhalterGUI/            # Warehouse keeper presentation layer
│   ├── LagerhalterSteuerung/      # Warehouse keeper business logic
│   ├── SachbearbeiterGUI/         # Clerk role presentation layer
│   ├── SachbearbeiterSteuerung/   # Clerk role business logic
│   └── WAWIDBModel/               # JPA entities & persistence layer
├── docs/
│   ├── WAWI_Kunde_AF_Tabelle.pdf  # Use case table, Kunde domain
│   ├── WAWI_Kunde_CD.pdf          # Class diagram, Kunde domain
│   ├── social_preview.svg         # Repository header graphic (source)
│   ├── social_preview_light.png   # Header graphic, light theme
│   ├── social_preview_dark.png    # Header graphic, dark theme
│   ├── social_card.png            # Social-preview card
│   └── render.sh                  # Header graphic render script
├── pom.xml                        # Maven build (fat-JAR assembly, JUnit)
├── .github/                       # CI workflows, funding
├── CITATION.cff
├── CONTRIBUTING.md
├── SECURITY.md
├── LICENSES/
│   └── MIT.txt                    # MIT License of the files written in 2026
├── NOTICE                         # Terms of each path, third-party code, edits
└── README.md
```

## Getting Started

### Prerequisites

- Java JDK 11+
- Apache Maven 3.6.3+
- MySQL 8.0, reachable on `localhost:3306` (required for persistence and the tests)
- Two icon resources under `src/Bootloader/src/wawi/gui/bootloader/gui/resources/` are preserved as symlinks; on Windows, clone with `git clone -c core.symlinks=true …` so the login window renders its logo

### Database Setup

The persistence layer is configured in `src/WAWIDBModel/src/META-INF/persistence.xml`, which defines two `RESOURCE_LOCAL` persistence units: `WAWIDBDEVPU` (development) and `WAWIDBPRODPU` (production). Both default to a local MySQL instance:

```text
jdbc:mysql://localhost:3306/wawidb   (user: root, password: wawipassword)
```

EclipseLink is configured with `drop-and-create-tables`, so each run drops and creates the tables when it first opens the database. Adjust the `javax.persistence.jdbc.*` properties to target a different database. The demo credentials are intended for a disposable local instance only and must not be reused in any real deployment.

Provision the database expected by the defaults:

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS wawidb;"
```

The tables made this way store amounts without decimal places. To keep the cents, run this after the first customer login of each run, before you enter a product:

```bash
mysql -u root -p wawidb -e "
  ALTER TABLE produkt MODIFY nettopreis DECIMAL(10,2);
  ALTER TABLE bestellung MODIFY gesamtnetto DECIMAL(10,2), MODIFY gesamtbrutto DECIMAL(10,2);"
```

### Build & Run

The build is driven by Maven. The assembly plugin produces a self-contained executable JAR whose manifest entry point is `wawi.gui.bootloader.gui.LoginGUI`:

```bash
mvn clean package
java -jar target/warehouse-management-system-1.0.0-jar-with-dependencies.jar
```

The first customer login of each run drops and creates the tables and fails, because they are empty: leave the application running, enter a row in `kunde`, and log in with its `kid` as the user ID. An order also needs one row each in `kategorie`, `lager` and `lagerort`, and in `produkt` an active product with stock. The two address fields of an order take only the letters a to z, digits and spaces; a full stop, a hyphen, an umlaut or an ß is refused.

Each start logs a `ClassNotFoundException` for the Nimbus look and feel, whose old package name Java 11 no longer has. This is expected and harmless: the window opens with the default look.

`mvn clean package` runs the JUnit tests, which require a reachable MySQL instance matching `WAWIDBDEVPU`. To build without a database, skip the tests:

```bash
mvn clean package -DskipTests
```

## Documentation

The use-case table and the Javadoc comments in the sources refer to requirements by the course's LF identifiers. In the table, LF150 covers the product catalogue and order creation, LF160 the order history and cancellation, and LF170 customer messages; the Javadoc of `neueBestellungAnlegen` gives LF160 for order creation. The requirements catalogue that defines them was written by the organisers of the course and is not part of this archive.

| Document | Description |
| ---------- | ------------- |
| [WAWI_Kunde_AF_Tabelle.pdf](docs/WAWI_Kunde_AF_Tabelle.pdf) | Use case table for the Kunde (Customer) domain |
| [WAWI_Kunde_CD.pdf](docs/WAWI_Kunde_CD.pdf) | Class diagram for the Kunde (Customer) domain |

## References

[1] E. Gamma, R. Helm, R. Johnson, and J. Vlissides, *Design Patterns: Elements of Reusable Object-Oriented Software*, Addison-Wesley, 1994.

[2] JSR 317: Java Persistence API 2.0 Specification, Oracle, 2009. [https://jcp.org/en/jsr/detail?id=317](https://jcp.org/en/jsr/detail?id=317)

[3] C. Szyperski, *Component Software: Beyond Object-Oriented Programming*, Addison-Wesley, 2002.

## Citation

Citation metadata is provided in [`CITATION.cff`](CITATION.cff); GitHub renders a *Cite this repository* action from it.

## Security

This is an archived project and is not actively maintained. See [`SECURITY.md`](SECURITY.md) for its support status and a note on the demo credentials.

## Licence

The sources under `src/` are the work of the student team and, in three components, of the organisers of the course; the two PDF documents under `docs/` are the team's. The author of the three empty frame classes (`FrameAdmin`, `FrameLagerhalter`, `FrameSachbearbeiter`) and that of the build in `pom.xml` are not recorded. The copyright lies with those who wrote these files, and this repository gives no licence for any of them. The first public states of this repository and the release v1.0.0 carried the MIT License in the name of Mert Torun alone; it gave no right to the work of others, which only those who wrote it can license. The files written for this repository in 2026, this README among them, are under the [MIT License](LICENSES/MIT.txt). [`NOTICE`](NOTICE) lists them and maps each path to its terms.

## Contact

**Mert Torun, M.Sc.**: Verification of Safety-Critical Systems · Information Security

The [Contact](https://mtorun0x7cd.com/contact) page of my website says how to reach me.
