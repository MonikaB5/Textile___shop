package textile.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import textile.entity.Customer;
import textile.util.HibernateUtil;

public class CustomerDAO {

    public Customer save(Customer customer) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(customer);
            tx.commit();
            return customer;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to save customer: " + e.getMessage(), e);
        }
    }

    public List<Customer> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Customer c ORDER BY c.id", Customer.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch customers: " + e.getMessage(), e);
        }
    }

    public Customer getById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Customer c WHERE c.id = :id", Customer.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch customer by id: " + e.getMessage(), e);
        }
    }

    public boolean update(Customer customer) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Customer existing = session.get(Customer.class, customer.getId());
            if (existing == null) {
                tx.commit();
                return false;
            }
            existing.setName(customer.getName());
            existing.setEmail(customer.getEmail());
            existing.setPhone(customer.getPhone());
            existing.setAddress(customer.getAddress());
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to update customer: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Customer customer = session.get(Customer.class, id);
            if (customer == null) {
                tx.rollback();
                return false;
            }
            session.remove(customer);
            tx.commit();
            return true;
        } catch (Exception e) {
            rollback(tx);
            throw new RuntimeException("Failed to delete customer: " + e.getMessage(), e);
        }
    }

    public long countCustomers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(c) FROM Customer c", Long.class).uniqueResult();
            return count == null ? 0 : count;
        } catch (Exception e) {
            throw new RuntimeException("Failed to count customers: " + e.getMessage(), e);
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