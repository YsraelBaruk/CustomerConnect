package com.buildrun.customerConnect.controller;

import com.buildrun.customerConnect.controller.dto.ApiResponse;
import com.buildrun.customerConnect.controller.dto.CreateCustomerDto;
import com.buildrun.customerConnect.controller.dto.PaginationResponsne;
import com.buildrun.customerConnect.controller.dto.UpdateCustomerDto;
import com.buildrun.customerConnect.entity.CustomerEntity;
import com.buildrun.customerConnect.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(path = "/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<Void> createCustomer(@RequestBody CreateCustomerDto createCustomerDto) {
        var customer = customerService.createCustomer(createCustomerDto);
        return ResponseEntity.created(
                URI.create("/customers/"+customer.getId())
        ).build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CustomerEntity>> findAll(@RequestParam(name = "page", defaultValue = "0") Integer page,
                                                               @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                               @RequestParam(name = "orderBy", defaultValue = "desc") String orderBy,
                                                               @RequestParam(name = "cpf", required = false) String  cpf,
                                                               @RequestParam(name = "email", required = false) String email){
        var pageResp = customerService.findAll(page, pageSize, orderBy, cpf, email);
        return ResponseEntity.ok(new ApiResponse<>(
                pageResp.getContent(),
                new PaginationResponsne(pageResp.getNumber(), pageResp.getSize(), pageResp.getTotalElements(), pageResp.getTotalPages())
        ));
    }

    @GetMapping(path = "/{customerId}")
    public ResponseEntity<CustomerEntity> findById(@PathVariable("customerId") Long customerId){
        var customer = customerService.findById(customerId);
        return customer.isPresent() ?
                ResponseEntity.ok(customer.get()) :
                ResponseEntity.notFound().build();
    }

    @PutMapping(path = "/{customerId}")
    public ResponseEntity<ApiResponse<CustomerEntity>> updateById(@PathVariable("customerId") Long customerId,
                                                               @RequestBody UpdateCustomerDto dto){
        var customer = customerService.updateById(customerId, dto);
        return customer.isPresent() ?
                ResponseEntity.noContent().build() :
                ResponseEntity.notFound().build();
    }

    @DeleteMapping(path = "/{customerId}")
    public ResponseEntity<ApiResponse<CustomerEntity>> updateById(@PathVariable("customerId") Long customerId){
        var deleted = customerService.deleteById(customerId);
        return deleted ?
                ResponseEntity.noContent().build() :
                ResponseEntity.notFound().build();
    }
}
