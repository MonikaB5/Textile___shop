package textile.service;

import java.util.List;

import textile.dao.CustomerDAO;
import textile.entity.Customer;

public class CustomerService {

    private final CustomerDAO dao = new CustomerDAO();

    public List<Customer> getAll() {
        return dao.getAll();
    }

    public Customer getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer id");
        }
        Customer customer = dao.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found");
        }
        return customer;
    }

    public Customer create(Customer customer) {
        validate(customer);
        return dao.save(customer);
    }

    public Customer update(int id, Customer customer) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer id");
        }
        validate(customer);
        customer.setId(id);
        boolean ok = dao.update(customer);
        if (!ok) {
            throw new IllegalArgumentException("Customer not found");
        }
        return dao.getById(id);
    }

    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer id");
        }
        if (!dao.delete(id)) {
            throw new IllegalArgumentException("Customer not found");
        }
    }

    public long count() {
        return dao.countCustomers();
    }

    private void validate(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer data is required");
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!customer.getEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        customer.setName(customer.getName().trim());
        customer.setEmail(customer.getEmail().trim().toLowerCase());
        if (customer.getPhone() != null) {
            customer.setPhone(customer.getPhone().trim());
        }
        if (customer.getAddress() != null) {
            customer.setAddress(customer.getAddress().trim());
        }
    }
}