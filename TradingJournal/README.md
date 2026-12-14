# Trading Journal

A Java Swing desktop application for recording trades.
Data is stored in a Microsoft SQL Server database and accessed through JDBC.

## Features
- View all trades with calculated profit/loss
- Add a trade (with input validation)
- Delete a selected trade

## Requirements
- JDK 17 or newer
- SQL Server (Express edition is enough) with TCP/IP enabled on port 1433
- Microsoft JDBC Driver for SQL Server (the `mssql-jdbc-*.jre11.jar` file)

## Setup
1. Run `sql/schema.sql` in SQL Server Management Studio. It creates the
   `tradingjournal` database, the tables and some sample data.
2. Copy `db.properties.example` to `db.properties` and put your SQL Server
   password in it.
3. Download the JDBC driver, put the jar file in the `lib/` folder and add it
   to the project's Referenced Libraries.
4. Run `src/bg/unwe/tradingjournal/TradingJournalApp.java`.

## Project structure
- `sql/schema.sql` – database script
- `src/bg/unwe/tradingjournal/Db.java` – database connection
- `src/bg/unwe/tradingjournal/TradingJournalApp.java` – main window
- `src/bg/unwe/tradingjournal/TestConnection.java` – connection check