package dev.brunoaquino.pricing.domain;

public record CustomerId(String value) {

    public CustomerId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Customer id is required.");
        }
        value = value.trim();
    }
}
