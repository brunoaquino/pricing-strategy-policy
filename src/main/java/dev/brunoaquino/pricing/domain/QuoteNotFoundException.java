package dev.brunoaquino.pricing.domain;

public class QuoteNotFoundException extends DomainException {

    public QuoteNotFoundException(QuoteId id) {
        super("Quote " + id.value() + " was not found.");
    }
}
