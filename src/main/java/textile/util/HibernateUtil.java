package textile.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import textile.entity.Category;
import textile.entity.Customer;
import textile.entity.Order;
import textile.entity.OrderItem;
import textile.entity.Product;

public class HibernateUtil {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration config = new Configuration();

            String databaseUrl = env("DATABASE_URL");
            boolean postgres = databaseUrl != null
                    && (databaseUrl.startsWith("postgres:")
                            || databaseUrl.startsWith("postgresql:")
                            || databaseUrl.startsWith("jdbc:postgresql:"));

            if (postgres) {
                if (databaseUrl.startsWith("postgres:")) {
                    databaseUrl = databaseUrl.replaceFirst("^postgres:", "jdbc:postgresql:");
                } else if (databaseUrl.startsWith("postgresql:")) {
                    databaseUrl = "jdbc:" + databaseUrl;
                }
                String user = env("DB_USER");
                String password = env("DB_PASSWORD");
                String rawUrl = databaseUrl.replaceFirst("^jdbc:", "");
                java.net.URI uri = java.net.URI.create(rawUrl);
                if (uri.getUserInfo() != null) {
                    String[] parts = uri.getUserInfo().split(":", 2);
                    if (user == null) {
                        user = parts[0];
                    }
                    if (password == null && parts.length > 1) {
                        password = parts[1];
                    }
                    String clean = rawUrl.replace(uri.getUserInfo() + "@", "");
                    databaseUrl = "jdbc:" + clean;
                }
                config.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
                config.setProperty("hibernate.connection.url", databaseUrl);
                config.setProperty("hibernate.connection.username", user == null ? "" : user);
                config.setProperty("hibernate.connection.password", password == null ? "" : password);
                config.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            } else {
                String dbUrl = env("DB_URL",
                        "jdbc:mysql://" + env("DB_HOST", "localhost") + ":" + env("DB_PORT", "3306")
                                + "/" + env("DB_NAME", "textile_db")
                                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
                config.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
                config.setProperty("hibernate.connection.url", dbUrl);
                config.setProperty("hibernate.connection.username", env("DB_USER", "root"));
                config.setProperty("hibernate.connection.password", env("DB_PASSWORD", "pass123"));
                config.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
            }

            config.setProperty("hibernate.hbm2ddl.auto", "update");
            config.setProperty("hibernate.show_sql", env("SHOW_SQL", "false"));
            config.setProperty("hibernate.format_sql", "true");
            config.setProperty("hibernate.connection.provider_disables_autocommit", "false");

            config.addAnnotatedClass(Category.class);
            config.addAnnotatedClass(Customer.class);
            config.addAnnotatedClass(Order.class);
            config.addAnnotatedClass(OrderItem.class);
            config.addAnnotatedClass(Product.class);

            return config.buildSessionFactory();

        } catch (Exception e) {
            System.err.println("SessionFactory creation failed!");
            e.printStackTrace();
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }

    private static String env(String key) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static String env(String key, String defaultValue) {
        String value = env(key);
        return value == null ? defaultValue : value;
    }
}
