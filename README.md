# 🏥 Hospital Management System (Core Java)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-3A75B0?style=for-the-badge)

## Project Overview
This project is a standalone Java Desktop Application designed for a Hospital Management System. It strictly targets academic syllabus requirements focusing on **Core Java**, **JDBC**, **OOP principles**, and **Multithreading**. It is an ideal project for computer science students learning the fundamentals of Java backend and desktop GUIs.

## ✨ Features
- **Patient Management (`CRUD`)**: Add, Update, Delete, and Search Patients easily via an intuitive interface.
- **Multithreading Simulation**: Demonstrates thread-safety by simulating multiple concurrent data fetch/write operations in the background.
- **Caching Mechanism**: Implements an in-memory `ConcurrentHashMap` to significantly reduce database load and improve response times.
- **Modern Swing UI**: Clean, structured interface utilizing `JFrame`, `JPanel`, and `JTable` for tabular data.
- **Database Integration**: Fully integrated with MySQL using proper JDBC components (`PreparedStatement`, `ResultSet`).

## 🛠️ Tech Stack
- **Language**: Java 8+
- **GUI Framework**: Java Swing & AWT
- **Database**: MySQL Server
- **Database Driver**: MySQL Connector/J (`mysql-connector-j.jar`)

## 📂 Folder Structure
```text
HospitalManagementSystem/
 ├── database_setup.sql          # SQL scripts for DB/Table creation
 ├── lib/                        # Contains mysql-connector-j.jar
 └── src/
      ├── main/Main.java         # Application Entry point
      ├── model/                 # Data entities (e.g., Patient, Doctor)
      ├── dao/                   # Data Access Objects & Cache implementation
      ├── service/               # Business logic & Multithreading demo
      ├── util/DBConnection.java # JDBC connection utility
      └── ui/                    # Swing Forms and Panels
```

## 🧠 Architectural Highlights

### 1. GUI Flow
- GUI is built using standard Swing (`JFrame`, `GridLayout`, `BorderLayout`).
- The application begins with `LoginFrame` (Dummy credentials: **admin / admin**).
- Upon successful login, the `DashboardFrame` loads, embedding the `PatientPanel`.
- `PatientPanel` houses all CRUD operations via Buttons and TextFields, and displays data dynamically in an updating `JTable`.

### 2. Caching Implementation
- The `PatientDAO` utilizes a `ConcurrentHashMap<Integer, Patient>` as an in-memory cache.
- When `getPatientById` is called, the system first interrogates the cache.
- **Cache Hit:** If found, it returns the object directly, saving an expensive DB call.
- **Cache Miss:** If not found, it runs a SQL `SELECT`, parses the `ResultSet`, populates the cache, and then returns it.
- **Cache Sync:** When patients are inserted/updated, the cache is instantly synchronized to match the DB.

### 3. Multithreading Simulation
- A live simulation is triggered via `PatientService.simulateConcurrentAccess()` locally.
- Multiple `Thread` instances are spawned automatically when launching the app.
- These threads mimic several hospital receptionists interacting with the database simultaneously.
- Thread-safety is flawlessly maintained using `ConcurrentHashMap` and `synchronized` blocks inside the `PatientDAO` layer.

---

## 🚀 Setup & Execution Instructions

### Prerequisites
- [Java Development Kit (JDK)](https://www.oracle.com/java/technologies/downloads/) installed.
- MySQL Server installed and running.

### 1. Database Setup
1. Open your MySQL CLI or MySQL Workbench.
2. Run the `database_setup.sql` script to create the DB and tables:
   ```sql
   source path/to/database_setup.sql;
   ```
*(Note: Default JDBC credentials are set to `root` / `root`. If yours differ, update them in `src/util/DBConnection.java`)*

### 2. Compilation
Open your terminal, navigate to the root directory `HospitalManagementSystem`, and run:
```bash
mkdir -p bin
javac -cp "lib/mysql-connector-j.jar:src" $(find src -name "*.java") -d bin
```

### 3. Execution
Launch the compiled project (Ensure you are linking the imported JAR library):
```bash
java -cp "lib/mysql-connector-j.jar:bin" main.Main
```
> You will notice output in the terminal demonstrating the Multithreading & Cache operations simultaneously, followed by the GUI Login window appearing.

---
*Built with ❤️ for educational purposes.*
