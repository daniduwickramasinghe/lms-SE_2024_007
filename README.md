# Library Management System (LMS)

A Java-based Library Management System developed as part of the Software Engineering programming labs. This project demonstrates object-oriented programming, exception handling, graphical user interfaces, database connectivity, and multithreading.

## Overview

The Library Management System is designed to manage library items and borrowing operations through a Java Swing graphical user interface. It uses SQLite for persistent data storage and follows the Model-View-Controller (MVC) architecture to separate application logic from the user interface.

## Technologies Used

- **Programming Language:** Java
- **GUI:** Java Swing
- **Database:** SQLite
- **Database Connectivity:** JDBC
- **IDE:** IntelliJ IDEA
- **Version Control:** Git and GitHub

## Features

- Manage different library item types, including Books, DVDs, and Magazines.
- Manage library members.
- Add and retrieve library items.
- Handle borrowing and returning operations.
- Validate borrowing operations using custom exceptions.
- Store and retrieve data using an SQLite database.
- Use DAO classes to separate database operations from business logic.
- Apply MVC architecture to organize the application.
- Demonstrate multithreading and synchronization.
- Check overdue loans using a background daemon thread.

## Concepts Implemented

The project covers several Java programming concepts introduced throughout the laboratory sessions:

- Object-Oriented Programming (OOP)
- Encapsulation, Inheritance and Polymorphism
- Abstract Classes and Interfaces
- Java Collections Framework
- Custom Exception Handling
- Java Swing and Event Handling
- Model-View-Controller (MVC) Architecture
- JDBC and SQLite Database Operations
- Prepared Statements and SQL Constraints
- Multithreading and Synchronization
- Background Processing

## Project Structure

```text
lms-SE_2024_007/
│
├── src/
│   └── lms/
│       ├── dao/
│       ├── exception/
│       ├── model/
│       ├── service/
│       ├── ui/
│       ├── GuiMain.java
│       └── RaceDemo.java
│
├── Lib/
│   └── sqlite-jdbc.jar
│
├── docs/
│   └── threads-week12.png
│
├── .gitignore
└── README.md
```

## Requirements

- Java Development Kit (JDK 25 or compatible version)
- IntelliJ IDEA or another Java IDE
- SQLite JDBC driver

## Running the Application

1. Clone the repository:

   ```bash
   git clone https://github.com/YOUR-USERNAME/lms-SE_2024_007.git
   ```

2. Open the project in IntelliJ IDEA.

3. Ensure the SQLite JDBC driver is available in the `Lib` folder and added to the project classpath.

4. Run the `GuiMain.java` class to start the application.

The SQLite database is used to persist library information.

## Multithreading Demonstration

The project also includes a console-based `RaceDemo` class to demonstrate race conditions and synchronization.

It uses two threads to increment shared counters and compares the results of unsynchronized and synchronized operations.

The `OverdueChecker` class demonstrates how a daemon thread can periodically check overdue loans without directly interacting with Swing components.

## Author

Developed as part of the Software Engineering programming laboratory coursework.
