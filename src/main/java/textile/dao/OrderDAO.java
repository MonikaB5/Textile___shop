package textile.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import textile.entity.Order;
import textile.util.HibernateUtil;

public class OrderDAO {

    public Order save(Order order) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(order);
            tx.commit();
            return order;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to save order: " + e.getMessage(), e);
        }
    }

    public List<Order> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Order o LEFT JOIN FETCH o.customer ORDER BY o.id DESC", Order.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch orders: " + e.getMessage(), e);
        }
    }

    public Order getById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id",
                    Order.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order by id: " + e.getMessage(), e);
        }
    }

    public List<Order> getByCustomer(int customerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Order o LEFT JOIN FETCH o.customer WHERE o.customer.id = :customerId ORDER BY o.id DESC",
                    Order.class)
                    .setParameter("customerId", customerId)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch customer orders: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int id, String status) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int result = session.createMutationQuery("UPDATE Order o SET o.status = :status WHERE o.id = :id")
                    .setParameter("status", status)
                    .setParameter("id", id)
                    .executeUpdate();
            tx.commit();
            return result > 0;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Order order = session.get(Order.class, id);
            if (order == null) {
                tx.rollback();
                return false;
            }
            session.remove(order);
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to delete order: " + e.getMessage(), e);
        }
    }

    public long countOrders() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(o) FROM Order o", Long.class).uniqueResult();
            return count == null ? 0 : count;
        } catch (Exception e) {
            throw new RuntimeException("Failed to count orders: " + e.getMessage(), e);
        }
    }

    public double totalSales() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double total = session.createQuery("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o", Double.class).uniqueResult();
            return total == null ? 0 : total;
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate total sales: " + e.getMessage(), e);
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