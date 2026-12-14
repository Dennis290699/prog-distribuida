package com.programacion.distribuida.customers.services.interfaces;

import com.programacion.distribuida.customers.dtos.CustomerDto;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    List<CustomerDto> findAll();
    Optional<CustomerDto> findById(Long id);
    CustomerDto create(CustomerDto customerDto);
    Optional<CustomerDto> update(Long id, CustomerDto customerDto);
    boolean delete(Long id);
}
