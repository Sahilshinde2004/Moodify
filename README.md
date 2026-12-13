# Moodify

Moodify is a Java 17 Swing desktop application for browsing mood-based music recommendations. The default app starts from `src/App.java`; it includes song search, favourites, listening history, and bundled audio previews. Favourites and history are saved in `favourites.txt` and `history.txt`. No database setup is needed for this app.

## Run Moodify

Install Java 17 and Maven, open a terminal in the project directory, and run:

```powershell
mvn clean package
mvn exec:java
```

The app starts at the welcome screen. Select **Get Started**, then choose a mood to browse recommendations. Use **Back to Dashboard** in recommendations, favourites, or history to return to the dashboard, and **Back to Welcome** to return to the welcome screen. Search by song or artist, save favourites, view or clear listening history, and select **Play** to play a bundled preview.

## Run the database-backed version

The project also contains a separate database-backed UI. To use it normally:

1. Create the database by running `database/schema.sql` in MySQL.
2. Set `MOODIFY_DB_USER` and `MOODIFY_DB_PASSWORD`. Optionally set `MOODIFY_DB_URL` if MySQL is not at `jdbc:mysql://localhost:3306/moodify`.
3. Run `mvn exec:java -Dexec.mainClass=com.moodify.MoodifyApp`.

For a presentation without MySQL, run that version in demo mode:

```powershell
mvn exec:java -Dexec.mainClass=com.moodify.MoodifyApp -Dexec.args="--demo"
```

Demo mode uses sample data and keeps favourites and listening history in memory for that run only.

## Java concepts demonstrated

| Concept | Where it appears |
| --- | --- |
| Classes, objects, constructors, and methods | `com.moodify` application, models, and DAO |
| Method overloading | `MusicDao.recordListening` and `PayrollProcessor.process` |
| Constructor overloading | `SalariedEmployee` and `HourlyEmployee` |
| Abstract classes and interfaces | `Employee` and `Payable` in `com.moodify.payroll` |
| Inheritance and wrapper classes | `SalariedEmployee` / `HourlyEmployee` extend `Employee`; payroll uses `Integer` and `Double` |
| Static and final variables | Constants and immutable fields in the application and payroll classes |
| Exception handling | JDBC errors in the Swing UI and payroll demo |
| Packages | Code is organized under `com.moodify` packages |
| Multithreading for payroll processing | `PayrollProcessor` calculates payroll using a fixed thread pool |
| File handling and serialization | `PayrollReportStore` saves and loads a serialized payroll report |
| Swing GUI and JDBC | `MoodifyFrame`, `DatabaseConnection`, and `MusicDao` |

## Run the payroll concepts demo

This standalone demo does not connect to MySQL:

```text
mvn -q -DskipTests package
mvn -q exec:java -Dexec.mainClass=com.moodify.payroll.PayrollConceptDemo
```

The demo processes sample salaried and hourly employees concurrently, writes a serialized report to `payroll-report.ser` in the current directory, and reads it back.
