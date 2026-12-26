package textile;

import java.util.Map;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;
import textile.controller.CategoryController;
import textile.controller.CustomerController;
import textile.controller.DashboardController;
import textile.controller.OrderController;
import textile.controller.ProductController;
import textile.service.CategoryService;
import textile.util.HibernateUtil;

public class TextileApp {

    public static void main(String[] args) {
        int port = parsePort(System.getenv("PORT"));

        ProductController controller = new ProductController();
        CategoryController categoryController = new CategoryController();
        CustomerController customerController = new CustomerController();
        OrderController orderController = new OrderController();
        DashboardController dashboardController = new DashboardController();
        new CategoryService().seedDefaults();

        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson().updateMapper(mapper -> {
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }));
            config.http.defaultContentType = "application/json";
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
        });

        app.exception(IllegalArgumentException.class, (e, ctx) ->
                ctx.status(400).json(Map.of("error", e.getMessage())));

        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            String message = e.getMessage() == null ? "Internal server error" : e.getMessage();
            ctx.status(500).json(Map.of("error", message));
        });

        controller.registerRoutes(app);
        categoryController.registerRoutes(app);
        customerController.registerRoutes(app);
        orderController.registerRoutes(app);
        dashboardController.registerRoutes(app);

        app.events(event -> event.serverStopping(HibernateUtil::shutdown));
        Runtime.getRuntime().addShutdownHook(new Thread(HibernateUtil::shutdown));

        app.start(port);
        System.out.println("Textile Management System running on port " + port);
    }

    private static int parsePort(String value) {
        if (value != null && !value.isBlank()) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 7070;
    }
}
