package textile.controller;

import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import textile.entity.Customer;
import textile.service.CustomerService;

public class CustomerController {

    private final CustomerService service = new CustomerService();

    public void registerRoutes(Javalin app) {
        app.get("/api/customers", this::getCustomers);
        app.get("/api/customers/{id}", this::getCustomer);
        app.post("/api/customers", this::create);
        app.put("/api/customers/{id}", this::update);
        app.delete("/api/customers/{id}", this::delete);
    }

    private void getCustomers(Context ctx) {
        ctx.json(service.getAll());
    }

    private void getCustomer(Context ctx) {
        int id = parseId(ctx);
        ctx.json(service.getById(id));
    }

    private void create(Context ctx) {
        Customer customer = ctx.bodyAsClass(Customer.class);
        Customer saved = service.create(customer);
        ctx.status(201).json(saved);
    }

    private void update(Context ctx) {
        int id = parseId(ctx);
        Customer customer = ctx.bodyAsClass(Customer.class);
        ctx.json(service.update(id, customer));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx);
        service.delete(id);
        ctx.json(Map.of("message", "Customer deleted successfully"));
    }

    private int parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid customer id");
        }
    }
}