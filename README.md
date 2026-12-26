# Textile Shop Management

A Java 17, Hibernate ORM, Javalin, and MySQL/PostgreSQL textile shop management application.

## Features

- Product, category, customer, and order management
- Dashboard statistics and low-stock alerts
- Hibernate/HQL data access
- Responsive web interface
- Automatic textile category seeding

## Requirements

- JDK 17+
- Maven 3.8+
- MySQL or PostgreSQL

## Run

```bash
mvn clean compile exec:java
```

The application starts on `http://localhost:7070`.

By default, it connects to MySQL using:

- Host: `localhost`
- Port: `3306`
- Database: `textile_db`
- User: `root`
- Password: `pass123`
