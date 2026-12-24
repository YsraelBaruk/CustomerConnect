package com.buildrun.customerConnect.service;

import com.buildrun.customerConnect.controller.dto.CreateCustomerDto;
import com.buildrun.customerConnect.controller.dto.UpdateCustomerDto;
import com.buildrun.customerConnect.entity.CustomerEntity;
import com.buildrun.customerConnect.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.springframework.util.StringUtils.hasText;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerEntity createCustomer(CreateCustomerDto createCustomerDto) {
        var entity = new CustomerEntity();
        entity.setName(createCustomerDto.name());
        entity.setCpf(createCustomerDto.cpf());
        entity.setEmail(createCustomerDto.email());
        entity.setPhoneNumber(createCustomerDto.phoneNumber());
        return customerRepository.save(entity);
    }

    public Page<CustomerEntity> findAll(Integer page,
                                        Integer pageSize,
                                        String orderBy,
                                        String cpf,
                                        String email) {
        var pageRequest = getPageRequest(page, pageSize, orderBy);
        return findWithFilter(cpf, email, pageRequest);
    }

    private Page<CustomerEntity> findWithFilter(String cpf, String email, PageRequest pageRequest) {
        if (hasText(cpf) && hasText(email)) return customerRepository.findByCpfAndEmail(cpf, email, pageRequest);
        if (hasText(cpf)) return customerRepository.findByCpf(cpf, pageRequest);
        if (hasText(email)) return customerRepository.findByEmail(email, pageRequest);
        return customerRepository.findAll(pageRequest);
    }

    private PageRequest getPageRequest(Integer page, Integer pageSize, String orderBy) {
        var direction = Sort.Direction.DESC;
        if(orderBy.equalsIgnoreCase("asc")){
            direction = Sort.Direction.ASC;
        }
        return PageRequest.of(page, pageSize, direction, "createdAt");
    }

    public Optional<CustomerEntity> findById(Long customerId) {
        return customerRepository.findById(customerId);
    }

    public Optional<CustomerEntity> updateById(Long customerId, UpdateCustomerDto dto) {
        var customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            updateFields(dto, customer);
            customerRepository.save(customer.get());
        }
        return customer;
    }

    private void updateFields(UpdateCustomerDto dto, Optional<CustomerEntity> customer) {
        if (hasText(dto.name())) customer.get().setName(dto.name());
        if (hasText(dto.email())) customer.get().setEmail(dto.email());
        if (hasText(dto.phoneNumber())) customer.get().setPhoneNumber(dto.phoneNumber());
    }

    public boolean deleteById(Long customerId) {
        boolean exists = customerRepository.existsById(customerId);
        if (exists) {
            customerRepository.deleteById(customerId);
        }
        return exists;
    }
}
