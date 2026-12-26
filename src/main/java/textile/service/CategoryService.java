package textile.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import textile.dao.CategoryDAO;
import textile.entity.Category;

public class CategoryService {

    private final CategoryDAO dao = new CategoryDAO();

    public List<Category> getAll() {
        return dao.getAll();
    }

    public Category getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category id");
        }
        Category category = dao.getById(id);
        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }
        return category;
    }

    public Category create(Category category) {
        validate(category);
        return dao.save(category);
    }

    public Category update(int id, Category category) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category id");
        }
        validate(category);
        category.setId(id);
        boolean ok = dao.update(category);
        if (!ok) {
            throw new IllegalArgumentException("Category not found");
        }
        return dao.getById(id);
    }

    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category id");
        }
        if (!dao.delete(id)) {
            throw new IllegalArgumentException("Category not found");
        }
    }

    public long count() {
        return dao.countCategories();
    }

    public void seedDefaults() {
        Set<String> existingNames = dao.getAll().stream()
                .map(Category::getName)
                .filter(name -> name != null)
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        seedIfMissing(existingNames, "Cotton", "Cotton fabrics and garments");
        seedIfMissing(existingNames, "Silk", "Silk fabrics and garments");
        seedIfMissing(existingNames, "Wool", "Wool fabrics and garments");
        seedIfMissing(existingNames, "Linen", "Linen fabrics and garments");
        seedIfMissing(existingNames, "Synthetic", "Synthetic fabrics and garments");
    }

    private void seedIfMissing(Set<String> existingNames, String name, String description) {
        String normalizedName = name.toLowerCase(Locale.ROOT);
        if (existingNames.add(normalizedName)) {
            dao.save(new Category(name, description));
        }
    }

    private void validate(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category data is required");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        if (category.getName().trim().length() > 80) {
            throw new IllegalArgumentException("Category name cannot exceed 80 characters");
        }
        category.setName(category.getName().trim());
        if (category.getDescription() != null) {
            category.setDescription(category.getDescription().trim());
        }
    }
}