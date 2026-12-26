package textile.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import textile.entity.Product;
import textile.service.ProductService;

public class ProductController {

    private final ProductService service = new ProductService();

    public void registerRoutes(Javalin app) {
        app.get("/api/health", ctx -> ctx.json(Map.of("status", "ok", "service", "textile-management")));

        app.get("/api/products", this::getProducts);
        app.get("/api/products/stats", this::getStats);
        app.get("/api/products/categories", this::getCategories);
        app.get("/api/products/low-stock", this::getLowStock);
        app.get("/api/products/search", this::searchByName);
        app.get("/api/products/filter", this::filterByCategory);
        app.get("/api/products/price", this::findByPrice);
        app.get("/api/products/export", this::exportCsv);
        app.delete("/api/products/bulk", this::deleteMany);
        app.get("/api/products/{id}", this::getById);
        app.post("/api/products", this::create);
        app.put("/api/products/{id}", this::update);
        app.delete("/api/products/{id}", this::delete);
    }

    private void getProducts(Context ctx) {
        List<Product> list = service.search(
                ctx.queryParam("name"),
                ctx.queryParam("category"),
                parseOptionalDouble(ctx.queryParam("minPrice"), "minPrice"),
                parseOptionalDouble(ctx.queryParam("maxPrice"), "maxPrice"),
                ctx.queryParam("sort"));
        ctx.json(list);
    }

    private void getStats(Context ctx) {
        ctx.json(service.getStats());
    }

    private void getCategories(Context ctx) {
        ctx.json(service.getCategories());
    }

    private void getLowStock(Context ctx) {
        ctx.json(service.getLowStock());
    }

    private void getById(Context ctx) {
        ctx.json(service.getById(parseId(ctx)));
    }

    private void searchByName(Context ctx) {
        ctx.json(service.searchByName(ctx.queryParam("name")));
    }

    private void filterByCategory(Context ctx) {
        ctx.json(service.filterByCategory(ctx.queryParam("category")));
    }

    private void findByPrice(Context ctx) {
        Double min = parseOptionalDouble(ctx.queryParam("min"), "min");
        Double max = parseOptionalDouble(ctx.queryParam("max"), "max");
        ctx.json(service.findByPriceRange(min, max));
    }

    private void exportCsv(Context ctx) {
        List<Product> list = service.getAll(ctx.queryParam("sort"));
        StringBuilder csv = new StringBuilder("id,name,category,price,quantity\n");
        for (Product p : list) {
            csv.append(p.getId()).append(',')
                    .append(escapeCsv(p.getName())).append(',')
                    .append(escapeCsv(p.getCategory() == null ? "" : p.getCategory().getName())).append(',')
                    .append(p.getPrice()).append(',')
                    .append(p.getQuantity()).append('\n');
        }
        ctx.header("Content-Disposition", "attachment; filename=\"products.csv\"")
                .contentType("text/csv")
                .result(csv.toString());
    }

    private void create(Context ctx) {
        Product product = ctx.bodyAsClass(Product.class);
        Product saved = service.create(product);
        ctx.status(201).json(saved);
    }

    private void update(Context ctx) {
        int id = parseId(ctx);
        Product product = ctx.bodyAsClass(Product.class);
        ctx.json(service.update(id, product));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx);
        service.delete(id);
        ctx.json(Map.of("message", "Product deleted successfully"));
    }

    private void deleteMany(Context ctx) {
        Map<?, ?> body = ctx.bodyAsClass(Map.class);
        Object raw = body.get("ids");
        if (!(raw instanceof List<?> list)) {
            throw new IllegalArgumentException("ids must be a list");
        }
        List<Integer> ids = new ArrayList<>();
        for (Object o : list) {
            if (!(o instanceof Number n)) {
                throw new IllegalArgumentException("Invalid product id");
            }
            ids.add(n.intValue());
        }
        int deleted = service.deleteMany(ids);
        ctx.json(Map.of("deleted", deleted));
    }

    private int parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid product id");
        }
    }

    private Double parseOptionalDouble(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + field);
        }
    }

    private String escapeCsv(String text) {
        if (text == null) {
            return "";
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
