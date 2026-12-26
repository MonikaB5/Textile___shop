package textile.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import textile.dao.CustomerDAO;
import textile.dao.OrderDAO;
import textile.dao.ProductDAO;
import textile.entity.Customer;
import textile.entity.Order;
import textile.entity.OrderItem;
import textile.entity.Product;

public class OrderService {

    private final OrderDAO orderDao = new OrderDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final ProductDAO productDao = new ProductDAO();

    public List<Order> getAll() {
        return orderDao.getAll();
    }

    public Order getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid order id");
        }
        Order order = orderDao.getById(id);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        return order;
    }

    public List<Order> getByCustomer(int customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer id");
        }
        return orderDao.getByCustomer(customerId);
    }

    public Order create(int customerId, List<Map<String, Object>> items) {
        Customer customer = customerDao.getById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        double total = 0;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map<String, Object> item : items) {
            Integer productId = asInt(item.get("productId"));
            Integer quantity = asInt(item.get("quantity"));
            if (productId == null || quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Each item needs a valid productId and quantity");
            }
            Product product = productDao.getById(productId);
            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + productId);
            }
            if (product.getQuantity() < quantity) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }
            product.setQuantity(product.getQuantity() - quantity);
            double unitPrice = product.getPrice();
            orderItems.add(new OrderItem(null, product, quantity, unitPrice));
            total += quantity * unitPrice;
        }

        Order order = new Order(customer, "PENDING", total);
        order.setItems(orderItems);
        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
        }
        return orderDao.save(order);
    }

    public boolean updateStatus(int id, String status) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid order id");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }
        return orderDao.updateStatus(id, status.trim());
    }

    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid order id");
        }
        if (!orderDao.delete(id)) {
            throw new IllegalArgumentException("Order not found");
        }
    }

    public long countOrders() {
        return orderDao.countOrders();
    }

    public double totalSales() {
        return orderDao.totalSales();
    }

    private Integer asInt(Object value) {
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