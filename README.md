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

## Free cloud deployment

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/MonikaB5/Textile___shop)

The repository includes a Docker and Render deployment configuration.

1. Deploy [Neon PostgreSQL](https://neon.com/) and copy its PostgreSQL connection URL.
2. Create a free service at [Render](https://dashboard.render.com/) from this GitHub repository.
3. Select **Docker** runtime and use `./Dockerfile`.
4. Set `DATABASE_URL` to the Neon connection URL.
5. Set `SHOW_SQL` to `false`.
6. Deploy; Render provides the public HTTPS URL.
