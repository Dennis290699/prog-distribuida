package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PurchaseOrderService purchaseOrderService;

    @Inject
    public CustomerServiceImpl(CustomerRepository customerRepository, PurchaseOrderService purchaseOrderService) {
        this.customerRepository = customerRepository;
        this.purchaseOrderService = purchaseOrderService;
    }

    @Override
    public List<CustomerDto> findAll() {
        return customerRepository.streamAll()
                .map(this::toDtoWithOrders)
                .toList();
    }

    @Override
    public Optional<CustomerDto> findById(Long id) {
        return customerRepository.findByIdOptional(id)
                .map(this::toDtoWithOrders);
    }

    @Override
    public CustomerDto create(CustomerDto customerDto) {
        Customer customer = new Customer();
        customer.setName(customerDto.getName());
        customer.setEmail(customerDto.getEmail());
        customerRepository.persist(customer);
        return toDtoBasic(customer);
    }

    @Override
    public Optional<CustomerDto> update(Long id, CustomerDto customerDto) {
        return customerRepository.findByIdOptional(id).map(existing -> {
            if (customerDto.getName() != null) {
                existing.setName(customerDto.getName());
            }
            if (customerDto.getEmail() != null) {
                existing.setEmail(customerDto.getEmail());
            }
            return toDtoBasic(existing);
        });
    }

    @Override
    public boolean delete(Long id) {
        return customerRepository.deleteById(id);
    }

    private CustomerDto toDtoBasic(Customer customer) {
        return CustomerDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .version(customer.getVersion())
                .build();
    }

    private CustomerDto toDtoWithOrders(Customer customer) {
        return CustomerDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .version(customer.getVersion())
                .purchaseOrders(purchaseOrderService.findByCustomerId(customer.getId()))
                .build();
    }
}
