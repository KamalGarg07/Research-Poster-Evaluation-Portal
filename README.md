# Research Poster Evaluation Portal

A Java console application backed by MySQL and JDBC for registering research posters, managing evaluators, assigning reviews, recording criterion-wise scores, and generating ranking and review reports.

## Features

- Register posters with generated IDs (`RP-0001`, `RP-0002`, ...).
- Store evaluator profiles and areas of expertise.
- Assign posters to evaluators while preventing duplicate pairs.
- Record marks for each predefined criterion and validate mark limits.
- Calculate weighted scores out of 100.
- Print ranked results, evaluator summaries, assignments, and pending reviews.
- Uses JDBC prepared statements, OOP models/services, collections, streams, and custom validation exceptions.

> This is a console application, not a web application.

## Requirements

- JDK 8 or newer (JDK 17 or 21 recommended).
- MySQL Server 8.0 or newer.
- Maven 3.8+.
- Internet access for the first Maven build so Maven can download MySQL Connector/J.

## JDBC driver

MySQL Connector/J is declared as a Maven dependency in `pom.xml`:

`com.mysql:mysql-connector-j:9.4.0`

Maven downloads and manages the driver automatically. There is no machine-specific JAR path and no need to commit a connector JAR to this public repository.

## Database setup

1. Start your local MySQL server.
2. Run the schema script:

   ```bash
   mysql -u root -p < sql/schema.sql
   ```

   Or open `sql/schema.sql` in MySQL Workbench and execute it.

3. The script creates the `research_poster_portal` database, its tables, and five starter criteria. The starter weights total 100%.

## Configure database access

The application reads configuration from Java system properties first, then environment variables.

| Setting | Environment variable | Default |
|---|---|---|
| JDBC URL | `PORTAL_DB_URL` | `jdbc:mysql://localhost:3306/research_poster_portal?useSSL=false&serverTimezone=UTC` |
| Username | `PORTAL_DB_USER` | `root` |
| Password | `PORTAL_DB_PASSWORD` | empty |

Set the variables in your terminal before running the application. Do not commit real passwords.

**Windows PowerShell**

```powershell
$env:PORTAL_DB_URL = "jdbc:mysql://localhost:3306/research_poster_portal?useSSL=false&serverTimezone=UTC"
$env:PORTAL_DB_USER = "root"
$env:PORTAL_DB_PASSWORD = "your-local-mysql-password"
```

**Windows Command Prompt**

```bat
set PORTAL_DB_URL=jdbc:mysql://localhost:3306/research_poster_portal?useSSL=false&serverTimezone=UTC
set PORTAL_DB_USER=root
set PORTAL_DB_PASSWORD=your-local-mysql-password
```

**macOS / Linux**

```bash
export PORTAL_DB_URL='jdbc:mysql://localhost:3306/research_poster_portal?useSSL=false&serverTimezone=UTC'
export PORTAL_DB_USER='root'
export PORTAL_DB_PASSWORD='your-local-mysql-password'
```

If your local MySQL root account has no password, leave `PORTAL_DB_PASSWORD` unset. For anything beyond local development, create a dedicated least-privilege database user rather than using `root`.

## Build and run

From the repository root:

```bash
mvn clean package
mvn dependency:copy-dependencies
java -cp "target/classes:target/dependency/*" portal.Main
```

On Windows Command Prompt, use a semicolon in the Java classpath:

```bat
java -cp "target\classes;target\dependency\*" portal.Main
```

The first build resolves the JDBC dependency from Maven Central. The program tests the database connection at startup and then displays the console menu.

## Eclipse

1. Choose **File → Import → Maven → Existing Maven Projects**.
2. Select the extracted repository folder (the folder containing `pom.xml`).
3. Finish the import and allow Maven to resolve dependencies.
4. Set the database environment variables for the Eclipse Run Configuration.
5. Run `portal.Main` as a Java application.

## Suggested first-run workflow

1. Select **11** to view the starter scoring criteria.
2. Select **1** to register a poster.
3. Select **3** to add an evaluator.
4. Select **5** to assign the poster. Use the numeric database ID shown in the poster list, not the `RP-` display code.
5. Select **6** to record scores for all criteria.
6. Select **7** for ranked results.
7. Select **8** for evaluator-wise summaries.
8. Select **9** for pending reviews.
9. Select **10** to view assignments.

## Weighted score

For each criterion:

`(marks awarded / maximum marks) * criterion weight percentage`

The final score is the sum of the weighted criterion scores, out of 100. The starter weights are 25 + 25 + 20 + 15 + 15 = 100%.

## Repository safety

- Never commit database passwords, `.env` files, local database dumps, or real participant data.
- `.gitignore` excludes common local build and IDE files.
- The repository contains schema and source code only; it does not include a live database or credentials.

## Known scope and limitations

- Each poster/evaluator pair can be assigned only once.
- Each assignment can be evaluated once; editing or re-opening an evaluation is not implemented.
- A poster's ranking score is the average of its completed evaluator scores.
- The SQL schema targets MySQL; it is not database-vendor neutral.
