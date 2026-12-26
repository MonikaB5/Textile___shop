package textile.controller;

import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import textile.entity.Category;
import textile.service.CategoryService;

public class CategoryController {

    private final CategoryService service = new CategoryService();

    public void registerRoutes(Javalin app) {
        app.get("/api/categories", this::getCategories);
        app.get("/api/categories/{id}", this::getCategory);
        app.post("/api/categories", this::create);
        app.put("/api/categories/{id}", this::update);
        app.delete("/api/categories/{id}", this::delete);
    }

    private void getCategories(Context ctx) {
        ctx.json(service.getAll());
    }

    private void getCategory(Context ctx) {
        int id = parseId(ctx);
        ctx.json(service.getById(id));
    }

    private void create(Context ctx) {
        Category category = ctx.bodyAsClass(Category.class);
        Category saved = service.create(category);
        ctx.status(201).json(saved);
    }

    private void update(Context ctx) {
        int id = parseId(ctx);
        Category category = ctx.bodyAsClass(Category.class);
        ctx.json(service.update(id, category));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx);
        service.delete(id);
        ctx.json(Map.of("message", "Category deleted successfully"));
    }

    private int parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid category id");
        }
    }
}