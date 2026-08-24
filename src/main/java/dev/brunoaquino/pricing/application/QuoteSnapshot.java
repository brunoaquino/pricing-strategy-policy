package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Money;

import java.util.List;
import java.util.Objects;

/**
 * Running quote as seen by the next policy. Later policies compose on
 * this total; they do not re-read earlier implementations.
 */
public record QuoteSnapshot(List<Adjustment> applied, Money total) {

    public QuoteSnapshot {
        Objects.requireNonNull(applied);
        Objects.requireNonNull(total);
        applied = List.copyOf(applied);
    }

    public static QuoteSnapshot of(String currency, List<Adjustment> applied) {
        Money total = Money.zero(currency);
        for (Adjustment adjustment : applied) {
            total = total.plus(adjustment.amount());
        }
        return new QuoteSnapshot(applied, total);
    }
}
