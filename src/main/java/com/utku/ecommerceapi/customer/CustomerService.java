package com.utku.ecommerceapi.customer;

import com.utku.ecommerceapi.common.dto.PageResponse;
import com.utku.ecommerceapi.common.exception.InvalidRequestParameterException;
import com.utku.ecommerceapi.customer.dto.CreateCustomerRequest;
import com.utku.ecommerceapi.customer.dto.CustomerResponse;
import com.utku.ecommerceapi.customer.dto.UpdateCustomerRequest;
import com.utku.ecommerceapi.customer.exceptions.CustomerNotFoundException;
import com.utku.ecommerceapi.customer.exceptions.DuplicateCustomerEmailException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "firstName",
            "lastName",
            "createdAt"
    );

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;


    public PageResponse<CustomerResponse> getAll(
            int page,
            int size,
            String sortBy,
            Sort.Direction sortDirection
    ) {
        validatePagination(page, size);
        validateSortField(sortBy);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Customer> customerPage = customerRepository.findAllByActiveTrue(pageable);

        List<CustomerResponse> content = customerPage
                .getContent()
                .stream()
                .map(customerMapper::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                customerPage.getNumber(),
                customerPage.getSize(),
                customerPage.getTotalElements(),
                customerPage.getTotalPages(),
                customerPage.isFirst(),
                customerPage.isLast()
        );

    }

    public CustomerResponse getById(Long id) {

        Customer customer = findActiveCustomer(id);

        return customerMapper.toResponse(customer);
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {

        String normalizedEmail = normalizeEmail(request.email());
        validateEmailIsUnique(normalizedEmail);

        Customer customer = Customer.builder()
                .firstName(normalizeRequiredText(request.firstName()))
                .lastName(normalizeRequiredText(request.lastName()))
                .email(normalizedEmail)
                .phone(normalizeOptionalText(request.phone()))
                .active(true)
                .build();

        try {
            Customer savedCustomer = customerRepository.saveAndFlush(customer);
            return customerMapper.toResponse(savedCustomer);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateCustomerEmailException(normalizedEmail);
        }

    }

    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest request) {

        Customer customer = findActiveCustomer(id);

        String normalizedEmail = normalizeEmail(request.email());
        validateEmailIsUniqueForUpdate(normalizedEmail, customer.getId());

        customer.updateProfil(
                normalizeRequiredText(request.firstName()),
                normalizeRequiredText(request.lastName()),
                normalizeOptionalText(request.phone())
        );

        customer.changeEmail(normalizedEmail);

        try {
            customerRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateCustomerEmailException(normalizedEmail);
        }
        return customerMapper.toResponse(customer);

    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findActiveCustomer(id);
        customer.deactivate();
    }

    private Customer findActiveCustomer(Long id) {

        return customerRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));

    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestParameterException("Page number cannot be negative");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestParameterException("Page size must be between 1 and 100");
        }
    }

    private void validateSortField(String sortField) {
        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new InvalidRequestParameterException("Invalid customer sort field. Allowed fields: " + ALLOWED_SORT_FIELDS);
        }
    }

    private void validateEmailIsUnique(String email) {
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateCustomerEmailException(email);
        }
    }

    private void validateEmailIsUniqueForUpdate(
            String email,
            Long customerId
    ) {
        if (customerRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        email,
                        customerId
                )) {
            throw new DuplicateCustomerEmailException(email);
        }
    }


    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeRequiredText(String value) {
        return value.trim();
    }

    private String normalizeOptionalText(String value) {

        if (value == null) {
            return null;
        }

        String normalizedValue = value.trim();

        return normalizedValue.isBlank()
                ? null
                : normalizedValue;
    }


}
