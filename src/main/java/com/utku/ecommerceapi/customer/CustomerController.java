package com.utku.ecommerceapi.customer;

import com.utku.ecommerceapi.common.dto.PageResponse;
import com.utku.ecommerceapi.customer.dto.CreateCustomerRequest;
import com.utku.ecommerceapi.customer.dto.CustomerResponse;
import com.utku.ecommerceapi.customer.dto.UpdateCustomerRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public PageResponse<CustomerResponse> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC")
            Sort.Direction direction
    ) {

        return customerService.getAll(page, size, sortBy, direction);

    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id) {
        return customerService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest request) {

        return customerService.create(request);

    }

    @PutMapping("/{id}")
    public CustomerResponse update(@Valid @RequestBody UpdateCustomerRequest request, @PathVariable Long id) {
        return customerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        customerService.delete(id);
    }
}
