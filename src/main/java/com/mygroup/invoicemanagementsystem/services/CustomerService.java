package com.mygroup.invoicemanagementsystem.services;

import com.mygroup.invoicemanagementsystem.entities.CustomerEntity;
import com.mygroup.invoicemanagementsystem.repositories.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerEntity createCustomer(CustomerEntity customerEntity) {
        return customerRepository.save(customerEntity);
    }
}
