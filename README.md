# The Internet Airline

A Java Servlet / JSP airline reservation web application built with Maven and deployed to Apache Tomcat.

## Prerequisites

- **Java Development Kit (JDK):** Java 8 or newer (`pom.xml` compiles to Java 8 bytecode).
- **Apache Tomcat:** Tomcat 10.1+ / 11 (the included batch scripts target `C:\apache-tomcat-11.0.29` by default).
- **Maven:** Included via the Maven Wrapper (`mvnw.cmd` + `.mvn\wrapper\`), so a global Maven installation is not required.
- **MySQL Server (Optional):** Required only if running against an external MySQL database instead of the built-in embedded H2 fallback.

---

## Quick Start (Windows)

### 1. Check Tomcat Path
If Tomcat is not installed at `C:\apache-tomcat-11.0.29`, update `CATALINA_HOME` at the top of both:
- `run-tomcat.bat`
- `stop-tomcat.bat`

### 2. Run with Embedded Database (Zero-Config, No MySQL Required)
Double-click or run from the project root:
```bat
run-tomcat-embedded.bat
```
This sets `DB_MODE=embedded` and runs `run-tomcat.bat`, using an in-memory H2 database initialized automatically from `src/main/resources/db/schema.sql` and `src/main/resources/db/seed.sql`.

### 3. Run with MySQL (with Automatic H2 Fallback)
```bat
run-tomcat.bat
```
`run-tomcat.bat` will:
1. Package `target\internet-airline.war` using `.\mvnw.cmd package -DskipTests`.
2. Stop any running Tomcat instance, remove any previous exploded `internet-airline` folder, and copy the WAR to `%CATALINA_HOME%\webapps\internet-airline.war`.
3. Start Tomcat in a separate window.

Once started, open:
- **Application URL:** `http://localhost:8080/internet-airline/`

### 4. Stop Tomcat
```bat
stop-tomcat.bat
```

---

## Database Setup & Configuration

`DatabaseUtil` checks the following environment variables at startup:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_MODE` | *(unset)* | Set to `embedded` to skip MySQL and use in-memory H2 immediately. |
| `DB_URL` | `jdbc:mysql://localhost:3306/internet_airline?...` | JDBC URL for MySQL. |
| `DB_USER` | `root` | MySQL username. |
| `DB_PASSWORD` | `""` (empty) | MySQL password. |

- **Automatic Fallback:** If `DB_MODE` is not `embedded` and MySQL cannot be reached or rejects the credentials, the app logs a warning and falls back to the embedded H2 database (`jdbc:h2:mem:internet_airline;MODE=MySQL;...`).
- **Manual MySQL Setup:** Create the `internet_airline` database in MySQL and run the SQL scripts in order:
  1. `db/schema.sql` (creates `Customer`, `City`, `Flight`, `Reservation` tables and MySQL triggers)
  2. `db/seed.sql` (loads 50 cities, 3 sample customers, and deterministic flights for today and upcoming days)

---

## Sample Customer Accounts

The seed data includes three test accounts you can use at login:

| Name | Email | Password |
| --- | --- | --- |
| Alice Smith | `alice@airline.com` | `password123` |
| Bob Johnson | `bob@airline.com` | `securepass` |
| Charlie Brown | `charlie@airline.com` | `mypassword` |

*(Confirmation emails are simulated and printed to the Tomcat console/logs via `EmailService`.)*

---

## Building the WAR Manually

```bat
.\mvnw.cmd clean package -DskipTests
```

This produces `target\internet-airline.war`, which can also be deployed manually to any Jakarta Servlet 5.0+ compatible container (such as Tomcat 10.1 or Tomcat 11).

---

## Project Structure

```text
├── db/                          # Standalone MySQL schema and seed scripts
├── src/main/
│   ├── java/com/internetairline/
│   │   ├── dao/                 # CustomerDAO, FlightDAO, ReservationDAO
│   │   ├── model/               # City, Customer, Flight, Reservation
│   │   ├── servlet/             # Servlets for search, booking, auth, checkout
│   │   └── util/                # DatabaseUtil, EmailService
│   ├── resources/db/            # Classpath schema.sql & seed.sql for auto-init
│   └── webapp/                  # JSP pages, static HTML, CSS, WEB-INF/web.xml
├── pom.xml                      # Maven WAR build configuration
├── mvnw.cmd                     # Maven Wrapper script (Windows)
├── run-tomcat.bat               # Build WAR and deploy/start Tomcat
├── run-tomcat-embedded.bat      # Launch Tomcat in embedded H2 mode
└── stop-tomcat.bat              # Shutdown Tomcat
```
