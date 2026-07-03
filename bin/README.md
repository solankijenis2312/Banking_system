# 🏦 Banking Management System

A console-based **Banking Management System** built with **Core Java** and **JDBC**, backed by a **MySQL** database. Supports user registration/login, opening bank accounts, and performing debit, credit, and transfer transactions with proper transaction handling (commit/rollback).

---

## ✨ Features

- **User Authentication** — Register and log in with email + password.
- **Account Management** — Open a new bank account with an auto-generated unique account number and a 4-digit security PIN.
- **Debit Money** — Withdraw funds after PIN verification, with balance checks.
- **Credit Money** — Deposit funds into an account after PIN verification.
- **Transfer Money** — Transfer funds between two accounts atomically (both debit and credit succeed together, or the whole transaction rolls back).
- **Check Balance** — View current balance after PIN verification.
- **Auto Table Creation** — `user` and `accounts` tables are created automatically on first run if they don't exist.

---

## 🛠️ Tech Stack

| Layer        | Technology              |
|--------------|--------------------------|
| Language     | Java (JDK 21)             |
| Database     | MySQL                     |
| Connectivity | JDBC (`mysql-connector-j`)|
| IDE          | Eclipse (project also works in VS Code / IntelliJ) |

---

## 📁 Project Structure

```
Banking_system/
├── src/
│   └── BankingManagement/
│       ├── BankingApp.java        # Main entry point — menu-driven CLI
│       ├── Launch.java            # Alternate entry point (initializes DB tables)
│       ├── ConnectionFactory.java # Centralized DB connection handler
│       ├── Crud.java              # Creates `user` and `accounts` tables
│       ├── User.java              # Register / Login logic
│       ├── Accounts.java          # Account creation & lookup logic
│       └── AccountManager.java    # Debit / Credit / Transfer / Balance logic
├── .classpath
├── .project
└── README.md
```

---

## ⚙️ Prerequisites

- [JDK 21](https://www.oracle.com/java/technologies/downloads/) or later
- [MySQL Server](https://dev.mysql.com/downloads/mysql/) (running locally)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (JDBC driver JAR)
- An IDE — Eclipse, IntelliJ IDEA, or VS Code with the **Extension Pack for Java**

---

## 🚀 Setup & Installation

### 1. Clone the repository
```bash
git clone https://github.com/<your-username>/Banking_system.git
cd Banking_system
```

### 2. Set up the MySQL database
Make sure MySQL is running locally, then simply run the application — `Crud.java` will automatically create the `banking_system` database's `user` and `accounts` tables on first launch.

> If the `banking_system` schema itself doesn't exist yet, create it first:
> ```sql
> CREATE DATABASE banking_system;
> ```

### 3. Configure database credentials
Open `src/BankingManagement/ConnectionFactory.java` and update these values to match your local MySQL setup:

```java
public static final String URL= "jdbc:mysql://localhost:3306/banking_system";
public static final String USERNAME= "root";
public static final String PASS= "";
```

> ⚠️ Do the same in `Crud.java` (it currently has its own copy of these credentials).

### 4. Add the MySQL JDBC driver
Download **mysql-connector-j** and add it to your project's build path / classpath:
- **Eclipse**: Right-click project → *Build Path* → *Configure Build Path* → *Libraries* → *Add External JARs*
- **VS Code**: Add the `.jar` to a `lib/` folder and reference it in `.classpath`, or manage it via the Java Projects panel

### 5. Run the application
Run `BankingApp.java` — it's the main entry point with the full menu (register, login, banking operations).

```bash
javac -d bin -cp "lib/mysql-connector-j-x.x.x.jar" src/BankingManagement/*.java
java -cp "bin:lib/mysql-connector-j-x.x.x.jar" BankingManagement.BankingApp
```

Or simply run it from your IDE.

---

## 🧭 How It Works

1. On launch, choose **Register** to create a login (full name, email, password) or **Login** with existing credentials.
2. After logging in, if you don't have a bank account yet, you'll be prompted to open one (initial deposit + 4-digit PIN).
3. From the account menu, choose to **Debit**, **Credit**, **Transfer**, or **Check Balance** — each protected by your security PIN.
4. Transfers use manual transaction control (`commit`/`rollback`) so money is never deducted from one account without being credited to the other.

---

## 🔒 Known Limitations / Future Improvements

- Passwords are currently stored in plain text — hashing (e.g. BCrypt) would be a good next step.
- DB credentials are hardcoded — moving these to a config file or environment variables is recommended before any real deployment.
- No Maven/Gradle build file yet — dependency management is manual via Eclipse User Libraries.
- Could add a GUI (JavaFX/Swing) as a future enhancement.

---

## 👤 Author

**Jenish Solanki**
B.E. Computer Science & Engineering, Government Engineering College, Patan

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
