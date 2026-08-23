# Coffee Shop Management System

A backend console application built with Java and PostgreSQL for managing a coffee shop's daily operations, including menu items, customer data, and order processing.

## ⭐Features
* **Menu Management:** View, add, and organize coffee shop items and prices.
* **Customer Data Handling:** Manage customer information securely.
* **Order Processing:** Create and track orders with basic business logic.
* **Input Validation:** Validates user inputs to prevent incorrect data entry.
* **Database Persistence:** Stores all application data in a relational database using PostgreSQL and JDBC.

## 🛠️ Tech Stack
* **Language:** Java (Core, OOP)
* **Database:** PostgreSQL
* **Data Access:** JDBC (Java Database Connectivity)
* **Build Tool:** Maven
* **IDE:** IntelliJ IDEA

## 📂 Project Structure
```
src/
├── config/
│   ├── DatabaseConfig   # Database connection settings
│   └── ModelFactory     # Factory pattern for object creation
├── models/
│   ├── Customer         # Customer entity
│   ├── MenuItem         # Menu item entity
│   ├── Order            # Order entity
│   └── OrderItem        # Order item entity
└── Main.java            # Entry point of the application
```


## ⚙️ Getting Started / Installation

To run this project locally, follow these steps:

### Prerequisites
* Java JDK (17 or higher)
* PostgreSQL installed on your machine

## 1. Clone the repository

* git clone https://github.com/lo777gl-gif/Coffee-shop-Management-system

## 2. Set up the Database

* Open your PostgreSQL terminal or pgAdmin and create a new database:

* CREATE DATABASE projectdb;
    
* Apply this script:

        CREATE TABLE customers (
            id SERIAL PRIMARY KEY,
            phone VARCHAR(20) NOT NULL,
            email VARCHAR(100),
            loyalty_points INTEGER DEFAULT 0
        );

        CREATE TABLE menu_items (
            id SERIAL PRIMARY KEY,
            name VARCHAR(100) NOT NULL,
            category VARCHAR(50),
            price NUMERIC(10,2) NOT NULL,
            is_available BOOLEAN DEFAULT TRUE
        );

        CREATE TABLE orders (
            id SERIAL PRIMARY KEY,
            customer_id INTEGER REFERENCES customers(id) ON DELETE SET NULL,
            order_time TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
            status VARCHAR(20) NOT NULL,
            total_amount NUMERIC(10,2) NOT NULL
        );

        CREATE TABLE order_items (
            id SERIAL PRIMARY KEY,
            order_id INTEGER REFERENCES orders(id) ON DELETE CASCADE,
            menu_item_id INTEGER REFERENCES menu_items(id) ON DELETE RESTRICT,
            quantity INTEGER NOT NULL,
            price_at_time NUMERIC(10,2) NOT NULL
        );

## 3. Configure Database Connection

* Open DatabaseConfig.java in the config package.

* Update your PostgreSQL URL, username, and password:

        private static final String URL = "jdbc:postgresql://localhost:5432/projectdb";
        private static final String USER = "postgres";
        private static final String PASSWORD = "your_password";

## 4. Run the Application

* Open the project in IntelliJ IDEA.

* Run the Main.java file.

## 👤 Author

    Nuraly Auyelkhan — Software Engineering Student at Astana IT University (AITU)
