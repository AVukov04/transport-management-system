# Transport Management System

[![Tests](https://github.com/AVukov04/transport-management-system/actions/workflows/tests.yml/badge.svg)](https://github.com/AVukov04/transport-management-system/actions/workflows/tests.yml)

Imagine you run a transport company. Ivan is driving a truck from Sofia to Varna until Thursday, and someone tries to send him to Burgas on the same Thursday. Someone else loads 25 tons on a 20-ton truck. This application keeps track of the companies, drivers, vehicles, clients and transports, and stops such mistakes before they are saved.

It runs in the console and is written in Java 21 with Hibernate 7, MySQL and Gradle, as a university project.

## What it looks like

You pick a number from the menu and answer the questions:

```
===== TRANSPORT COMPANY =====
1. Companies
2. Clients
3. Vehicles
4. Employees
5. Transports
6. Reports
7. Transports file
0. Exit
Choice:
```

A saved transport in the list:

```
#1 Sofia -> Varna | 2027-03-10 - 2027-03-12 | cargo 8000 kg | price: 1200.00 (NOT paid) | driver: Ivan Ivanov | vehicle: CA1234AB | client: Maria Petrova | company: Speedy Trans
```

And what happens when a transport is not possible:

```
Error: The driver has another transport in this period!
Error: The cargo is heavier than the capacity of the vehicle (20 tons)!
```

## What it can do

- **Manage the data:** add, edit, delete and list companies, clients, vehicles, employees and transports
- **Find things quickly:** sort and filter companies by name and revenue, employees by salary and qualifications, transports by destination
- **Follow the payments:** mark transports as paid, list the unpaid ones and see how much each client owes
- **Show reports:** number and total sum of the transports, results of each driver, revenue for a period
- **Work with files:** save the transports to a CSV file and show the contents of such a file

## How to run it

Choose **one** of the two ways:

| | You need | Good for |
| --- | --- | --- |
| **A. With Docker** | Only Docker | Trying the application quickly |
| **B. Without Docker** | Java and MySQL 8 | Working on the code |

### A. With Docker

You don't need Java, MySQL or any settings. Make sure Docker is running, then:

```
git clone https://github.com/AVukov04/transport-management-system.git
cd transport-management-system
docker compose run --rm app
```

Docker builds the application, starts the database, waits until it is ready and opens the menu. The first time takes a few minutes, after that it is much faster.

Next time, run only the last command. Other useful commands:

| Command | What it does |
| --- | --- |
| `docker compose down` | Stops the database and **keeps** your data |
| `docker compose down -v` | Stops the database and **deletes** your data |
| `docker compose build` | Builds the application again, needed after a change in the code |

The CSV files you save from the menu appear in the `files` folder of the project.

### B. Without Docker

You need **Java (JDK) 17 or newer**, which you can check with `java -version`, and a running **MySQL 8** server. The project itself uses JDK 21, but Gradle downloads it if you don't have it. Gradle comes with the project, so you don't install it.

**1. Download the project**

```
git clone https://github.com/AVukov04/transport-management-system.git
cd transport-management-system
```

Run the commands below in this folder.

**2. Create the database**

Open MySQL Workbench or the `mysql` console as an administrator (usually `root`) and run:

```sql
CREATE DATABASE transport_company_db;
CREATE USER 'tms'@'localhost' IDENTIFIED BY 'tms';
GRANT ALL PRIVILEGES ON transport_company_db.* TO 'tms'@'localhost';
```

This creates an empty database and a user for the application. The tables are created automatically on the first start.

**3. Create the settings file**

Copy the template:

```
# Windows
copy src\main\resources\hibernate.properties.template src\main\resources\hibernate.properties

# macOS and Linux
cp src/main/resources/hibernate.properties.template src/main/resources/hibernate.properties
```

It already contains the user and the password from step 2. If you chose different ones, change them in the new file. Git ignores it.

**4. Start the application**

```
# Windows
.\gradlew run -q --console=plain

# macOS and Linux
./gradlew run -q --console=plain
```

The first start takes longer, because the libraries are downloaded. Next time, run only this command.

### Your first transport

A transport needs a company, a client, a vehicle and a driver, so add them first, in this order:

1. **Companies → Add**
2. **Clients → Add**
3. **Vehicles → Add**, for example a `TRUCK` with capacity 20
4. **Employees → Add**, with role `DRIVER`
5. **Transports → Add**

Some questions ask for an id. It is the number after `#` in the lists, for example `#1`.

### If something goes wrong

| Problem | Solution |
| --- | --- |
| A long error with `Communications link failure` | MySQL is not running. Start it and choose from the menu again |
| `Access denied for user` | The user and password in `hibernate.properties` are not the ones in your MySQL |
| Docker cannot connect to its daemon or API | Docker is installed but not running. Open Docker Desktop and try again |

<details>
<summary><b>Settings through environment variables</b></summary>

These replace the values from `hibernate.properties`, so a real password does not have to be stored in the project:

| Variable | Meaning |
| --- | --- |
| `TMS_DB_URL` | JDBC address of the database |
| `TMS_DB_USER` | User |
| `TMS_DB_PASSWORD` | Password |

</details>

## Tests

```
./gradlew test
```

The tests need no setup: they use an H2 database in memory. GitHub Actions also runs them on MySQL 8.4 and checks that the application starts in Docker. To do the same locally, set `TMS_TEST_DB_URL`, `TMS_TEST_DB_USER` and `TMS_TEST_DB_PASSWORD`.

> The tests delete everything in their database. That is why they refuse to run on a MySQL database that is not named `tms_test`.

## Main rules

- **One transport a day.** A driver or a vehicle is busy on every day of a transport, including the first and the last. Dates have no hours, so the program cannot know whether a second transport would fit.
- **Cargo** needs a weight and a description, fits in the capacity and does not travel by bus. A tanker needs a driver with `HAZARDOUS_CARGO`.
- **Passengers** travel only by bus, up to its capacity. More than 12 need a driver with `PASSENGER_OVER_12`.
- **Changes cannot break upcoming transports.** A driver keeps the role and the qualifications they need, and a vehicle keeps a suitable type and capacity. Finished transports do not limit changes.
- **Revenue is not the same as payments.** Revenue counts every transport that has arrived, paid or not. The unpaid amount also includes upcoming transports.

## How it is built

```
menu  →  service  →  dao  →  database
```

| Package | Purpose |
| --- | --- |
| `menu` | Reads the input and prints the results |
| `service` | Business rules and transactions |
| `validator` | Checks of a single object |
| `dao` | Queries |
| `entity`, `enums` | Data model |
| `dto` | Rows of the reports and of the CSV file |

Some decisions worth a look:

- **Two users at the same time.** Checking that a driver is free and saving the transport happen in one transaction that first locks the driver and the vehicle. `ConcurrentChangesTest` runs two users against each other.
- **One query per list.** Transports are loaded together with their driver, vehicle, client and company, and a test counts the SQL statements.
- **CSV that is safe to open.** The file is UTF-8 with a marker, so Excel shows Cyrillic correctly, and text that looks like a formula is not executed.

## Limitations and ideas

- The CSV file is only shown, not imported into the database. If Excel opens it in a single column, use *Data → From Text/CSV* and choose a comma as the separator.
- Dates without hours allow only one transport a day, even for short trips.
- If two people edit the same company at once, the second one overwrites the first.
- Possible next steps: hours of departure and arrival, JSON export, a web version.

## Documentation and license

A detailed description in Bulgarian is in [docs/Документация.md](docs/Документация.md).

The project is available under the [MIT License](LICENSE).
