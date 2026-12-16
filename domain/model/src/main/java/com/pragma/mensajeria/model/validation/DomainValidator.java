package com.pragma.mensajeria.model.validation;

import com.pragma.mensajeria.model.exception.BusinessException;

public final class DomainValidator {

    private DomainValidator() {
    }


    public static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(message);
        }
    }

    public static void requireMatch(String value, String regex, String message) {
        if (value == null || !value.matches(regex)) {
            throw new BusinessException(message);
        }
    }

}
