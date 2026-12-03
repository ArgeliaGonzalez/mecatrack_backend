package com.mecatrack.api.proyecto.common.infrastructure.exception;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}