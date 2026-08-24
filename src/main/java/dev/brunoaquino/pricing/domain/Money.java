package dev.brunoaquino.pricing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {

    public Money {
        Objects.requireNonNull(amount, "Amount is required.");
        if (currency == null || currency.length() != 3) {
            throw new DomainException("Currency must be a 3-letter ISO code.");
        }
        amount = amount.setScale(2, RoundingMode.HALF_EVEN);
        currency = currency.toUpperCase();
    }

    public static Money of(String amount, String currency) {
        return new Money(new BigDecimal(amount), currency);
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money times(int quantity) {
        if (quantity <= 0) {
            throw new DomainException("Quantity must be greater than zero.");
        }
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
    }

    public Money percent(BigDecimal rate) {
        Objects.requireNonNull(rate, "Rate is required.");
        if (rate.signum() < 0) {
            throw new DomainException("Rate cannot be negative.");
        }
        return new Money(amount.multiply(rate), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    public Money requireNonNegative() {
        if (amount.signum() < 0) {
            throw new DomainException("Amount cannot be negative.");
        }
        return this;
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new DomainException("Cannot mix currencies " + currency + " and " + other.currency + ".");
        }
    }
}
