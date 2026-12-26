package textile.controller;

import java.util.HashMap;
import java.util.Map;

import io.javalin.Javalin;
import io.javalin.http.Context;
import textile.service.CustomerService;
import textile.service.OrderService;
import textile.service.ProductService;

public class DashboardController {

    private final ProductService productService = new ProductService();
    private final CustomerService customerService = new CustomerService();
    private final OrderService orderService = new OrderService();

    public void registerRoutes(Javalin app) {
        app.get("/api/dashboard/stats", this::getStats);
        app.get("/api/dashboard/low-stock", this::getLowStock);
    }

    private void getStats(Context ctx) {
        Map<String, Object> productStats = productService.getStats();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productStats.get("totalProducts"));
        stats.put("totalCustomers", customerService.count());
        stats.put("totalOrders", orderService.countOrders());
        stats.put("availableStock", productStats.get("totalStock"));
        stats.put("totalSales", orderService.totalSales());
        stats.put("lowStockCount", productStats.get("lowStockCount"));
        ctx.json(stats);
    }

    private void getLowStock(Context ctx) {
        ctx.json(productService.getLowStock());
    }
}