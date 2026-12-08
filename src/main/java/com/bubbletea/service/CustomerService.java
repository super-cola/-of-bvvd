package com.bubbletea.service;

import com.bubbletea.dto.CustomerRequest;
import com.bubbletea.dto.CustomerResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Customer;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.OrderRepository;
import java.sql.SQLException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository repository;
    private final OrderRepository orders;

    public CustomerService(CustomerRepository repository, OrderRepository orders) {
        this.repository = repository;
        this.orders = orders;
    }

    public List<CustomerResponse> findAll() {
        return repository.findAll().stream().map(CustomerResponse::from).toList();
    }

    private Customer findCustomer(long id) {
        return repository.findById(id).orElseThrow(() ->
                new BusinessException(404, "UNKNOWN_CUSTOMER", "Customer " + id + " does not exist"));
    }

    public CustomerResponse findById(long id) {
        return CustomerResponse.from(findCustomer(id));
    }

    public CustomerResponse create(CustomerRequest request) {
        return CustomerResponse.from(repository.save(new Customer(request.name(), request.type())));
    }

    @Transactional
    public CustomerResponse replace(long id, CustomerRequest request) {
        Customer customer = findCustomer(id);
        customer.setName(request.name());
        customer.setType(request.type());
        return CustomerResponse.from(customer);
    }

    @Transactional
    public void delete(long id) {
        Customer customer = findCustomer(id);
        if (orders.existsByCustomerId(id)) {
            throw customerHasOrders(id);
        }
        try {
            repository.delete(customer);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            // PostgreSQL enforces the order-to-customer foreign key, including concurrent orders.
            if (ex.getMostSpecificCause() instanceof SQLException cause && "23503".equals(cause.getSQLState())) {
                throw customerHasOrders(id);
            }
            throw ex;
        }
    }

    private BusinessException customerHasOrders(long id) {
        return new BusinessException(400, "CUSTOMER_HAS_ORDERS", "Customer " + id + " has orders");
    }
}
