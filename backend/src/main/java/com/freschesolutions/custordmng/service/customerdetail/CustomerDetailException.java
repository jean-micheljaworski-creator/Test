package com.freschesolutions.custordmng.service.customerdetail;

import com.freschesolutions.custordmng.exception.business.BusinessRuleException;

/**
 * Thrown when a business rule in Customer Detail Maintenance (CUSTMNT1) is violated.
 * Mapped to HTTP 422 by GlobalExceptionHandler.
 */
public class CustomerDetailException extends BusinessRuleException {

    public CustomerDetailException(String message) {
        super(message);
    }

    public CustomerDetailException(String message, Throwable cause) {
        super(message, cause);
    }
}
