package com.utku.ecommerceapi.common.exception;

import com.utku.ecommerceapi.cart.exceptions.CartItemNotFoundException;
import com.utku.ecommerceapi.cart.exceptions.CartNotFoundException;
import com.utku.ecommerceapi.cart.exceptions.InvalidCartQuantityException;
import com.utku.ecommerceapi.catalog.brand.exceptions.BrandNotFoundException;
import com.utku.ecommerceapi.catalog.brand.exceptions.DuplicateBrandNameException;
import com.utku.ecommerceapi.catalog.category.exceptions.CategoryNotFoundException;
import com.utku.ecommerceapi.catalog.category.exceptions.DuplicateCategoryException;
import com.utku.ecommerceapi.catalog.product.exceptions.DuplicateProductSkuException;
import com.utku.ecommerceapi.catalog.product.exceptions.ProductionNotFoundException;
import com.utku.ecommerceapi.customer.address.exceptions.AddressNotFoundException;
import com.utku.ecommerceapi.customer.exceptions.CustomerNotFoundException;
import com.utku.ecommerceapi.customer.exceptions.DuplicateCustomerEmailException;
import com.utku.ecommerceapi.inventory.exceptions.InsufficientStockException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidReservationException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidStockQuantityException;
import com.utku.ecommerceapi.inventory.exceptions.InventoryNotFoundException;
import com.utku.ecommerceapi.order.exceptions.EmptyCartException;
import com.utku.ecommerceapi.order.exceptions.InvalidOrderStatusTransitionException;
import com.utku.ecommerceapi.order.exceptions.OrderNotFoundException;
import com.utku.ecommerceapi.order.exceptions.ProductUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ApiError> handleCategoryNotFoundException(
            CategoryNotFoundException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null);

    }

    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<ApiError> handleDuplicateCategoryException(
            DuplicateCategoryException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {

        Map<String, String> validationErrors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.put(error.getField(), error.getDefaultMessage())
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                validationErrors);
    }


    @ExceptionHandler(BrandNotFoundException.class)
    public ResponseEntity<ApiError> handleBrandNotFoundException(
            BrandNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }


    @ExceptionHandler(DuplicateBrandNameException.class)
    public ResponseEntity<ApiError> handleDuplicateBrandNameException(
            DuplicateBrandNameException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(DuplicateProductSkuException.class)
    public ResponseEntity<ApiError> handleDuplicateProductSkuException(
            DuplicateProductSkuException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<ApiError> handleInventoryNotFoundException(
            InventoryNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(ProductionNotFoundException.class)
    public ResponseEntity<ApiError> handleProductionNotFoundException(
            ProductionNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(InvalidRequestParameterException.class)
    public ResponseEntity<ApiError> handleInvalidRequestParameter(
            InvalidRequestParameterException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler({InvalidReservationException.class, InvalidStockQuantityException.class})
    public ResponseEntity<ApiError> handleInventoryBusinessRule(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> handleInsufficientStock(
            InsufficientStockException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(DuplicateCustomerEmailException.class)
    public ResponseEntity<ApiError> handleDuplicateCustomerEmailException(
            DuplicateCustomerEmailException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleCustomerNotFoundException(
            CustomerNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<ApiError> handleAddressNotFound(
            AddressNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(InvalidCartQuantityException.class)
    public ResponseEntity<ApiError> handleInvalidCartQuantity(
            InvalidCartQuantityException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler({
            CartNotFoundException.class,
            CartItemNotFoundException.class
    })
    public ResponseEntity<ApiError> handleCartResourceNotFound(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(
            {
                    EmptyCartException.class,
                    ProductUnavailableException.class
            }
    )
    public ResponseEntity<ApiError> handleCheckoutConflict(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiError> handleOrderNotFound(
            OrderNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(InvalidOrderStatusTransitionException.class)
    public ResponseEntity<ApiError> handleInvalidOrderStatusTransition(
            InvalidOrderStatusTransitionException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            String path,
            Map<String, String> validationErrors
    ) {

        ApiError error = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                validationErrors
        );
        return ResponseEntity.status(status).body(error);
    }


}
