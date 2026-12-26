package textile.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import textile.entity.Category;
import textile.entity.Product;
import textile.util.HibernateUtil;

public class ProductDAO {

    public Product save(Product product) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(product);
            tx.commit();
            return product;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to save product: " + e.getMessage(), e);
        }
    }

    public List<Product> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p LEFT JOIN FETCH p.category ORDER BY p.id", Product.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch products: " + e.getMessage(), e);
        }
    }

    public Product getById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p LEFT JOIN FETCH p.category WHERE p.id = :id", Product.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch product by id: " + e.getMessage(), e);
        }
    }

    public List<Product> search(String name, String categoryName, Double minPrice, Double maxPrice, String sort) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder("FROM Product p LEFT JOIN FETCH p.category WHERE 1=1");
            Map<String, Object> params = new HashMap<>();

            if (name != null && !name.isBlank()) {
                hql.append(" AND lower(p.name) LIKE lower(:name)");
                params.put("name", "%" + name.trim() + "%");
            }
            if (categoryName != null && !categoryName.isBlank()) {
                hql.append(" AND lower(p.category.name) = lower(:category)");
                params.put("category", categoryName.trim());
            }
            if (minPrice != null) {
                hql.append(" AND p.price >= :minPrice");
                params.put("minPrice", minPrice);
            }
            if (maxPrice != null) {
                hql.append(" AND p.price <= :maxPrice");
                params.put("maxPrice", maxPrice);
            }

            hql.append(" ORDER BY ").append(orderClause(sort));

            Query<Product> query = session.createQuery(hql.toString(), Product.class);
            params.forEach(query::setParameter);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to search products: " + e.getMessage(), e);
        }
    }

    public List<Product> searchByName(String name) {
        return search(name, null, null, null, "id_asc");
    }

    public List<Product> filterByCategory(String categoryName) {
        return search(null, categoryName, null, null, "id_asc");
    }

    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        return search(null, null, minPrice, maxPrice, "price_asc");
    }

    public List<Product> findLowStock(int threshold) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Product p LEFT JOIN FETCH p.category WHERE p.quantity <= :threshold ORDER BY p.quantity ASC",
                    Product.class)
                    .setParameter("threshold", threshold)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch low stock products: " + e.getMessage(), e);
        }
    }

    public List<Category> getCategories() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Category c ORDER BY c.name", Category.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch categories: " + e.getMessage(), e);
        }
    }

    public List<Object[]> getCategoryOverview() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT c.name, COUNT(p), COALESCE(SUM(p.quantity), 0), COALESCE(SUM(p.price * p.quantity), 0) "
                            + "FROM Category c LEFT JOIN c.products p GROUP BY c.name ORDER BY c.name",
                    Object[].class)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch category overview: " + e.getMessage(), e);
        }
    }

    public long countProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(p) FROM Product p", Long.class).uniqueResult();
            return count == null ? 0 : count;
        } catch (Exception e) {
            throw new RuntimeException("Failed to count products: " + e.getMessage(), e);
        }
    }

    public long totalStock() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session.createQuery("SELECT COALESCE(SUM(p.quantity), 0) FROM Product p", Long.class).uniqueResult();
            return total == null ? 0 : total;
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate total stock: " + e.getMessage(), e);
        }
    }

    public double totalInventoryValue() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double total = session.createQuery(
                    "SELECT COALESCE(SUM(p.price * p.quantity), 0) FROM Product p",
                    Double.class).uniqueResult();
            return total == null ? 0 : total;
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate inventory value: " + e.getMessage(), e);
        }
    }

    public boolean update(Product product) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Product existing = session.get(Product.class, product.getId());
            if (existing == null) {
                tx.commit();
                return false;
            }
            existing.setName(product.getName());
            existing.setCategory(product.getCategory());
            existing.setPrice(product.getPrice());
            existing.setQuantity(product.getQuantity());
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to update product: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, id);
            if (product == null) {
                tx.rollback();
                return false;
            }
            session.remove(product);
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to delete product: " + e.getMessage(), e);
        }
    }

    public int deleteByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int result = session.createMutationQuery("DELETE FROM Product p WHERE p.id IN :ids")
                    .setParameter("ids", ids)
                    .executeUpdate();
            tx.commit();
            return result;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to delete products: " + e.getMessage(), e);
        }
    }

    private String orderClause(String sort) {
        if (sort == null) {
            return "p.id ASC";
        }
        return switch (sort) {
            case "name_asc" -> "p.name ASC";
            case "name_desc" -> "p.name DESC";
            case "price_asc" -> "p.price ASC";
            case "price_desc" -> "p.price DESC";
            case "quantity_asc" -> "p.quantity ASC";
            case "quantity_desc" -> "p.quantity DESC";
            case "id_desc" -> "p.id DESC";
            default -> "p.id ASC";
        };
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            try {
                tx.rollback();
            } catch (Exception ignored) {
            }
        }
    }
}