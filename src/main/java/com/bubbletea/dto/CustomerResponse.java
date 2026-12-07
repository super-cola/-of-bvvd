package com.bubbletea.dto;

import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;

public record CustomerResponse(long id, String name, CustomerType type) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getType());
    }
}
