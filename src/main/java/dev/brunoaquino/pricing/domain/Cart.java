package dev.brunoaquino.pricing.domain;

import java.util.List;
import java.util.Objects;

public record Cart(List<CartLine> lines) {

    public Cart {
        Objects.requireNonNull(lines, "Cart lines are required.");
        if (lines.isEmpty()) {
            throw new DomainException("A cart needs at least one line.");
        }
        String currency = lines.get(0).unitPrice().currency();
        for (CartLine line : lines) {
            if (!currency.equals(line.unitPrice().currency())) {
                throw new DomainException("Cart lines must share one currency.");
            }
        }
        lines = List.copyOf(lines);
    }

    public String currency() {
        return lines.get(0).unitPrice().currency();
    }

    public Money merchandiseTotal() {
        Money total = Money.zero(currency());
        for (CartLine line : lines) {
            total = total.plus(line.lineTotal());
        }
        return total;
    }
}
