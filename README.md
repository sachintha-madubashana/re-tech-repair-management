# ReTech Repair Management

ReTech is a JavaFX desktop application for managing repair-shop workflows, including customers, device intake, repair status, spare-parts inventory, invoices, and reports. It connects directly to a local MySQL database; it is not a hosted web application.

> **Project status:** This is a coursework/demo project. The included SQL dump contains sample customer and repair-shop records. Use a disposable local database and test data only; do not use it to manage real customer or financial records.

## Requirements

- Java Development Kit (JDK) 25
- MySQL Server, running locally
- A terminal, or an IDE that supports Maven projects

The repository includes Maven Wrapper scripts, so a separate Maven installation is not required.

## Run locally

1. Clone the repository and move into its root directory:

   ```sh
   git clone https://github.com/sachintha-madubashana/re-tech-repair-management.git
   cd re-tech-repair-management
   ```

2. From the repository root, connect to MySQL with an administrator account that can create databases and users (replace `root` if your MySQL administrator uses a different username):

   ```sh
   mysql -u root -p
   ```

   At the `mysql>` prompt, create a local database and application user, replacing the example password with your own:

   ```sql
   CREATE DATABASE re_tech CHARACTER SET utf8mb4;
   CREATE USER 'retech_app'@'localhost' IDENTIFIED BY 'replace-with-a-local-password';
   GRANT ALL PRIVILEGES ON re_tech.* TO 'retech_app'@'localhost';
   ```

3. Still in the administrator's MySQL session, import the sample schema and data:

   ```sql
   SOURCE database/re_tech_db.sql;
   ```

   The dump creates the schema and loads the demo records, including the demo login. Import it into an empty local database; do not import it repeatedly or into a database containing data you need to keep. Exit the MySQL client with `exit` when the import completes.

4. Create a file named `.env` in the repository root with your local connection settings. This file is ignored by Git; do not commit it.

   ```properties
   db.database=re_tech
   db.username=retech_app
   db.password=replace-with-a-local-password
   db.port=3306
   hibernate.ddl-auto=validate
   ```

   These are Java properties, not shell environment-variable declarations. The application reads `.env` from the current working directory. `validate` checks that the imported database schema matches the application without changing it.

5. Start the application from the repository root:

   **Windows (PowerShell):**

   ```powershell
   .\mvnw.cmd javafx:run
   ```

   **macOS / Linux:**

   ```sh
   ./mvnw javafx:run
   ```

   Maven downloads the project dependencies on the first run. Keep MySQL running and launch the app from the repository root so it can find `.env`.

## Demo login

The included demo database has this login:

| Username | Password |
| --- | --- |
| `admin` | `admin` |

These credentials are intentionally public and are only for a local demonstration. Do not use them for a deployed application or any account containing real data. The SQL dump contains sample records; treat them as demo data and do not expose a live database or application using this shared login.

## Build

To compile and package the application without launching the UI:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean package
```

**macOS / Linux:**

```sh
./mvnw clean package
```

## Troubleshooting

- **Database connection error:** Confirm MySQL is running, `.env` is in the repository root, and the database name, port, username, and password are correct.
- **Schema validation error:** Confirm that `database/re_tech_db.sql` was imported successfully and that `.env` points to the `re_tech` database.
- **Java version error:** Check `java -version` and use JDK 25.
- **Login rejected:** Confirm the demo SQL dump was imported, then use the credentials in [Demo login](#demo-login).

## Technology

- Java 25 and JavaFX
- Maven
- MySQL and Hibernate ORM
- Password4j with BCrypt password hashing