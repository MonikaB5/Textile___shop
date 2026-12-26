package textile.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import textile.dao.CategoryDAO;
import textile.dao.ProductDAO;
import textile.entity.Category;
import textile.entity.Product;

public class ProductService {

    public static final int LOW_STOCK_THRESHOLD = 10;

    private final ProductDAO dao = new ProductDAO();
    private final CategoryDAO categoryDao = new CategoryDAO();

    public List<Product> getAll(String sort) {
        return dao.search(null, null, null, null, sort);
    }

    public Product getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid product id");
        }
        Product product = dao.getById(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        return product;
    }

    public List<Product> search(String name, String categoryName, Double minPrice, Double maxPrice, String sort) {
        if (minPrice != null && minPrice < 0) {
            throw new IllegalArgumentException("Minimum price must be >= 0");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("Maximum price must be >= 0");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        return dao.search(name, categoryName, minPrice, maxPrice, sort);
    }

    public List<Product> searchByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        return dao.searchByName(name);
    }

    public List<Product> filterByCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }
        return dao.filterByCategory(categoryName);
    }

    public List<Product> findByPriceRange(Double minPrice, Double maxPrice) {
        if (minPrice == null && maxPrice == null) {
            throw new IllegalArgumentException("Provide min or max price");
        }
        if (minPrice != null && minPrice < 0) {
            throw new IllegalArgumentException("Minimum price must be >= 0");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("Maximum price must be >= 0");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        return dao.search(null, null, minPrice, maxPrice, "price_asc");
    }

    public List<Product> getLowStock() {
        return dao.findLowStock(LOW_STOCK_THRESHOLD);
    }

    public List<Category> getCategories() {
        return dao.getCategories();
    }

    public Product create(Product product) {
        validate(product);
        if (product.getCategory() != null && product.getCategory().getId() > 0) {
            Category managed = categoryDao.getById(product.getCategory().getId());
            if (managed == null) {
                throw new IllegalArgumentException("Category not found");
            }
            product.setCategory(managed);
        }
        return dao.save(product);
    }

    public Product update(int id, Product product) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid product id");
        }
        validate(product);
        product.setId(id);
        boolean ok = dao.update(product);
        if (!ok) {
            throw new IllegalArgumentException("Product not found");
        }
        return getById(id);
    }

    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid product id");
        }
        if (!dao.delete(id)) {
            throw new IllegalArgumentException("Product not found");
        }
    }

    public int deleteMany(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("No product ids provided");
        }
        return dao.deleteByIds(ids);
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", dao.countProducts());
        stats.put("totalStock", dao.totalStock());
        stats.put("totalInventoryValue", dao.totalInventoryValue());
        stats.put("lowStockThreshold", LOW_STOCK_THRESHOLD);
        stats.put("lowStockCount", dao.findLowStock(LOW_STOCK_THRESHOLD).size());

        List<Map<String, Object>> categories = new ArrayList<>();
        for (Object[] row : dao.getCategoryOverview()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", row[0]);
            item.put("count", row[1]);
            item.put("stock", row[2]);
            item.put("value", row[3]);
            categories.add(item);
        }
        stats.put("categoryOverview", categories);
        return stats;
    }

    private void validate(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product data is required");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (product.getName().trim().length() > 100) {
            throw new IllegalArgumentException("Product name cannot exceed 100 characters");
        }
        if (product.getCategory() != null && product.getCategory().getId() > 0) {
            // category referenced by id; name will be loaded from DB
        } else if (product.getCategory() == null || product.getCategory().getName() == null || product.getCategory().getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required");
        }
        product.setName(product.getName().trim());
        if (product.getCategory() != null && product.getCategory().getName() != null) {
            product.getCategory().setName(product.getCategory().getName().trim());
        }
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be >= 0");
        }
        if (product.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity must be >= 0");
        }
    }
}