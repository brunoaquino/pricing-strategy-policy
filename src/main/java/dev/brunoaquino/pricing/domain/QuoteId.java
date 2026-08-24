package dev.brunoaquino.pricing.domain;

import java.util.UUID;

public record QuoteId(UUID value) {

    public QuoteId {
        if (value == null) {
            throw new DomainException("Quote id is required.");
        }
    }

    public static QuoteId newId() {
        return new QuoteId(UUID.randomUUID());
    }

    public static QuoteId of(String raw) {
        try {
            return new QuoteId(UUID.fromString(raw));
        } catch (IllegalArgumentException ex) {
            throw new DomainException("Quote id must be a UUID.");
        }
    }
}
