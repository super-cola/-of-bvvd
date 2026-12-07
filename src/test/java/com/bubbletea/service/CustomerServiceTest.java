package com.bubbletea.service;

import com.bubbletea.error.BadRequestException;
import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;
import com.bubbletea.repository.CustomerRepository;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerServiceTest {
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CustomerService service = new CustomerService(repository);

    @Test
    void customerWithOrdersCannotBeDeleted() {
        when(repository.findById(4L)).thenReturn(Optional.of(new Customer("Lin", CustomerType.STUDENT)));
        doThrow(new DataIntegrityViolationException("Foreign key", new SQLException("Referenced", "23503")))
                .when(repository).flush();

        BadRequestException error = assertThrows(BadRequestException.class, () -> service.delete(4L));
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
