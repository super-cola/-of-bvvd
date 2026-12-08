package com.bubbletea.service;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.OrderRepository;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CustomerServiceTest {
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final CustomerService service = new CustomerService(repository, orders);

    @Test
    void existingOrdersPreventAnyDeleteAttempt() {
        Customer customer = new Customer("Lin", CustomerType.STUDENT);
        when(repository.findById(4L)).thenReturn(Optional.of(customer));
        when(orders.existsByCustomerId(4L)).thenReturn(true);

        BusinessException error = assertThrows(BusinessException.class, () -> service.delete(4L));
        assertEquals(400, error.getStatus());
        assertEquals("CUSTOMER_HAS_ORDERS", error.getError());
        verify(repository, never()).delete(customer);
        verify(repository, never()).flush();
    }

    @Test
    void missingCustomerReturns404BeforeCheckingOrders() {
        when(repository.findById(4L)).thenReturn(Optional.empty());

        BusinessException error = assertThrows(BusinessException.class, () -> service.delete(4L));
        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_CUSTOMER", error.getError());
        verifyNoInteractions(orders);
    }

    @Test
    void concurrentOrderInsertionStillProtectsTheCustomer() {
        when(repository.findById(4L)).thenReturn(Optional.of(new Customer("Lin", CustomerType.STUDENT)));
        doThrow(new DataIntegrityViolationException("Foreign key", new SQLException("Referenced", "23503")))
                .when(repository).flush();

        BusinessException error = assertThrows(BusinessException.class, () -> service.delete(4L));
        assertEquals("CUSTOMER_HAS_ORDERS", error.getError());
    }

    @Test
    void otherDatabaseFailuresKeepTheirOriginalCause() {
        when(repository.findById(4L)).thenReturn(Optional.of(new Customer("Lin", CustomerType.REGULAR)));
        var failure = new DataIntegrityViolationException("Unexpected constraint");
        doThrow(failure).when(repository).flush();

        assertSame(failure, assertThrows(DataIntegrityViolationException.class, () -> service.delete(4L)));
    }
}
