# Employee Project Allocation Manager

A small Spring Boot web application for employee records, project records, project assignments, Excel imports, and a weekly unassigned-employee email report.

## Requirements

- Java 17 or Java 21
- IntelliJ IDEA with Maven project support
- MySQL 8 or a compatible MySQL server

The project uses Spring Boot 3.5.16 and Apache POI 6.0.0. Its database starts empty; the application does not add sample employees or projects.

## MySQL setup

The default database name is `employee_manager`. The JDBC URL includes `createDatabaseIfNotExist=true`, so the MySQL account must have permission to create it. You can also create the database yourself and remove that URL option if preferred.

Set the database connection in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_manager?createDatabaseIfNotExist=true&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Replace `YOUR_MYSQL_PASSWORD` with your local MySQL password before running the app.

Edit these values directly in `src/main/resources/application.properties`. Hibernate creates or updates the three application tables at startup.

## Open and run in IntelliJ

1. Open the `EmployeeProjectAllocationManager` folder in IntelliJ, or open its `pom.xml` and choose to open it as a project.
2. Set the project SDK to Java 17 or Java 21 and reload the Maven project. The Maven compiler release, source, and target are explicitly set to Java 17.
3. Open `EmployeeProjectAllocationManagerApplication.java` and run its `main` method.
4. Visit [http://localhost:8080](http://localhost:8080). The application opens the employee catalog.

## Excel import

Upload an `.xlsx` workbook from the Employees page. The first row must contain these columns; header matching ignores case and surrounding spaces:

| Name | Email | Designation | Skills |
| --- | --- | --- | --- |
| Ava Shah | ava@example.com | Developer | Java, Spring Boot, MySQL |

Blank rows are skipped. Rows with an email already in the catalog update that employee; otherwise, a new employee is created. If a row is invalid, the import is rejected with the row number and the workbook is not partially applied.

## Weekly email report

Quartz runs the report at **9:00 AM every Monday in Asia/Kolkata** by default. It includes every employee who has no active project assignment. Change these settings directly in `application.properties`:

```properties
employee.report.recipient=dhanushmohanarangan@gmail.com
employee.report.timezone=Asia/Kolkata
employee.report.cron=0 0 9 ? * MON
```

Set a different email recipient in `employee.report.recipient`. Quartz uses six-field cron expressions, including seconds. For example, `0 30 10 ? * FRI` means 10:30 AM every Friday.

To enable delivery, enter your SMTP host, port, account name, and password directly in `application.properties`:

```properties
spring.mail.host=
spring.mail.port=
spring.mail.username=
spring.mail.password=
```

When these values are blank, the application still starts and the scheduled job logs that it skipped the email.

## Mail integration

The weekly report is outbound email. `EmailService.java` uses Spring's `JavaMailSender`, which provides the sending abstraction over Jakarta Mail; configure the SMTP server values above. IMAP is used to read messages from a mailbox, not to send the report. If you later want the application to read incoming messages, add a separate `ImapService.java` in the `service` package and configure the mailbox connection there. Keep SMTP settings for sending reports.

## Main pages

- `/employees` — employee catalog and Excel import
- `/projects` — project catalog
- `/assignments` — select a project, search unassigned employees by a comma-separated skill, assign, or unassign

Skill search compares complete comma-separated skill entries without regard to letter case. Searching for `java` matches `Java` in `Java`, `Java, Spring Boot`, or `Java, Spring Boot, Kafka`, and additional employee skills do not affect the match. Project required skills are displayed for reference and do not filter the search.
