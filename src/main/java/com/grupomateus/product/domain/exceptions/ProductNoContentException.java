package com.grupomateus.product.domain.exceptions;

public class ProductNoContentException extends RuntimeException {
    public ProductNoContentException(String message) {
        super(message);
    }
}
