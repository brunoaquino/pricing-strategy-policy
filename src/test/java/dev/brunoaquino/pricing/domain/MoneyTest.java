package dev.brunoaquino.pricing.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void scalesAndUppercasesCurrency() {
        Money money = new Money(new BigDecimal("19.9"), "brl");
        assertThat(money.amount()).isEqualByComparingTo("19.90");
        assertThat(money.currency()).isEqualTo("BRL");
    }

    @Test
    void percentUsesBankersRounding() {
        Money money = Money.of("10.00", "BRL").percent(new BigDecimal("0.15"));
        assertThat(money.amount()).isEqualByComparingTo("1.50");
    }

    @Test
    void rejectsMixedCurrencies() {
        assertThatThrownBy(() -> Money.of("10.00", "BRL").plus(Money.of("1.00", "USD")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("USD");
    }
}
