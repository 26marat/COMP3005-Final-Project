# COMP3005 Final Project

## Video Link
https://youtu.be/-39w7tEU1nA

## Prerequisites

Before running this application, ensure you have:

1. **Java 21** or higher

2. **Apache Maven** (If you are running from the command line, otherwise use IntelliJ's build tools)

## Database Setup

`DDL.sql` and `DML.sql` files are provided. Execute this files in pgAdmin or psql.

## Configuration

Before running the application, update the database connection details in `DatabaseConnection.java`:

```java
private static final String URL = "jdbc:postgresql://<ENTER-HOST>:<ENTER-PORT>/<ENTER-DATABASE-NAME>";
private static final String USER = "<ENTER-USERNAME>";        // Replace with your PostgreSQL username
private static final String PASSWORD = "<ENTER-PASSWORD>";    // Replace with your PostgreSQL password
```

## Compiling and Running the Application (Two Options)

### Option 1: Using Maven (Command Line)

**Prerequisites:** Ensure you are in the `app` directory where the `pom.xml` file is located.

```zsh
# Compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass=Main
```

### Option 2: Using IntelliJ IDEA (Downloading Maven is not Needed for this)

1. **Build the Project:**
    - Go to **Build -> Build Project**

2. **Run the Application:**
    - Open the `Main.java` file
    - Look for the green arrow next to the `main` method
    - Click the green arrow to run the application

3. **View Output:**
    - The application will run in the **Run** window at the bottom of IntelliJ
    - Interact with the menu by typing your choices in the console