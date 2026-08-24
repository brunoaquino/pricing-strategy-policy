package dev.brunoaquino.pricing.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuoteTest {

    @Test
    void totalIsTheSumOfAdjustments() {
        Quote quote = Quote.open(
                QuoteId.newId(),
                new CustomerId("cust-1"),
                Channel.DIRECT,
                RiskBand.LOW,
                null,
                cart(),
                List.of(
                        new Adjustment("list-price", "list", Money.of("40.00", "BRL")),
                        new Adjustment("coupon", "LAUNCH10", Money.of("-4.00", "BRL"))
                ),
                Instant.parse("2026-08-24T12:00:00Z")
        );
        assertThat(quote.total().amount()).isEqualByComparingTo("36.00");
    }

    @Test
    void refusesANegativeTotal() {
        assertThatThrownBy(() -> Quote.open(
                QuoteId.newId(),
                new CustomerId("cust-1"),
                Channel.DIRECT,
                RiskBand.LOW,
                "BAD",
                cart(),
                List.of(new Adjustment("coupon", "over-discount", Money.of("-50.00", "BRL"))),
                Instant.parse("2026-08-24T12:00:00Z")
        )).isInstanceOf(DomainException.class)
                .hasMessageContaining("negative");
    }

    private static Cart cart() {
        return new Cart(List.of(new CartLine("SKU-100", 1, Money.of("40.00", "BRL"))));
    }
}
