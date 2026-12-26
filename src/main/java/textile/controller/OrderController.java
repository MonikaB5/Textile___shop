package textile.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import textile.entity.Order;
import textile.service.OrderService;

public class OrderController {

    private final OrderService service = new OrderService();

    public void registerRoutes(Javalin app) {
        app.get("/api/orders", this::getOrders);
        app.get("/api/orders/{id}", this::getOrder);
        app.get("/api/orders/customer/{customerId}", this::getOrdersByCustomer);
        app.post("/api/orders", this::create);
        app.put("/api/orders/{id}/status", this::updateStatus);
        app.delete("/api/orders/{id}", this::delete);
    }

    private void getOrders(Context ctx) {
        ctx.json(service.getAll());
    }

    private void getOrder(Context ctx) {
        int id = parseId(ctx);
        ctx.json(service.getById(id));
    }

    private void getOrdersByCustomer(Context ctx) {
        int customerId = parseId(ctx);
        ctx.json(service.getByCustomer(customerId));
    }

    private void create(Context ctx) {
        Map<?, ?> body = ctx.bodyAsClass(Map.class);
        Object rawCustomerId = body.get("customerId");
        Object rawItems = body.get("items");

        Integer customerId = toInteger(rawCustomerId);
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Valid customerId is required");
        }

        List<Map<String, Object>> items;
        if (rawItems instanceof List<?> list) {
            items = list.stream()
                    .filter(Map.class::isInstance)
                    .map(m -> {
                        Map<?, ?> rawMap = (Map<?, ?>) m;
                        Map<String, Object> item = new LinkedHashMap<>();
                        rawMap.forEach((key, value) ->
                                item.put(String.valueOf(key), value));
                        return item;
                    })
                    .toList();
        } else {
            throw new IllegalArgumentException("items must be a list");
        }

        Order order = service.create(customerId, items);
        ctx.status(201).json(order);
    }

    private void updateStatus(Context ctx) {
        int id = parseId(ctx);
        Map<?, ?> body = ctx.bodyAsClass(Map.class);
        Object rawStatus = body.get("status");
        String status = rawStatus == null ? "" : String.valueOf(rawStatus);
        service.updateStatus(id, status);
        ctx.json(Map.of("message", "Order status updated successfully"));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx);
        service.delete(id);
        ctx.json(Map.of("message", "Order deleted successfully"));
    }

    private int parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid order id");
        }
    }

    private Integer toInteger(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}