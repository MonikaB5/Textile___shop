package textile.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import textile.entity.Category;
import textile.util.HibernateUtil;

public class CategoryDAO {

    public Category save(Category category) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(category);
            tx.commit();
            return category;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to save category: " + e.getMessage(), e);
        }
    }

    public List<Category> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Category c ORDER BY c.name", Category.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch categories: " + e.getMessage(), e);
        }
    }

    public Category getById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Category c WHERE c.id = :id", Category.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch category by id: " + e.getMessage(), e);
        }
    }

    public boolean update(Category category) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Category existing = session.get(Category.class, category.getId());
            if (existing == null) {
                tx.commit();
                return false;
            }
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to update category: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Category category = session.get(Category.class, id);
            if (category == null) {
                tx.rollback();
                return false;
            }
            session.remove(category);
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to delete category: " + e.getMessage(), e);
        }
    }

    public long countCategories() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(c) FROM Category c", Long.class).uniqueResult();
            return count == null ? 0 : count;
        } catch (Exception e) {
            throw new RuntimeException("Failed to count categories: " + e.getMessage(), e);
        }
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