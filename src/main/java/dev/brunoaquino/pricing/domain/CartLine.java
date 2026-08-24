package dev.brunoaquino.pricing.domain;

public record CartLine(String sku, int quantity, Money unitPrice) {

    public CartLine {
        if (sku == null || sku.isBlank()) {
            throw new DomainException("SKU is required.");
        }
        if (quantity <= 0) {
            throw new DomainException("Quantity must be greater than zero.");
        }
        if (unitPrice == null) {
            throw new DomainException("Unit price is required.");
        }
        unitPrice.requireNonNegative();
        sku = sku.trim();
    }

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
