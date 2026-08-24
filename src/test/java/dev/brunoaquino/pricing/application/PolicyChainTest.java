package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.domain.Cart;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.Money;
import dev.brunoaquino.pricing.domain.RiskBand;
import dev.brunoaquino.pricing.policy.CouponPolicy;
import dev.brunoaquino.pricing.policy.ListPricePolicy;
import dev.brunoaquino.pricing.policy.VolumeDiscountPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PolicyChainTest {

    @Test
    void orderIsTheProductContract() {
        QuoteContext context = QuoteContext.of(
                "cust-1",
                Channel.DIRECT,
                RiskBand.LOW,
                "LAUNCH10",
                new Cart(List.of(new CartLine("SKU-100", 3, Money.of("40.00", "BRL"))))
        );

        Money volumeThenCoupon = total(new PolicyChain(List.of(
                new ListPricePolicy(),
                new VolumeDiscountPolicy(3, new BigDecimal("0.05")),
                new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10")))
        )), context);

        Money couponThenVolume = total(new PolicyChain(List.of(
                new ListPricePolicy(),
                new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10"))),
                new VolumeDiscountPolicy(3, new BigDecimal("0.05"))
        )), context);

        assertThat(volumeThenCoupon.amount()).isEqualByComparingTo("102.60");
        assertThat(couponThenVolume.amount()).isEqualByComparingTo("102.00");
        assertThat(volumeThenCoupon).isNotEqualTo(couponThenVolume);
    }

    private static Money total(PolicyChain chain, QuoteContext context) {
        return QuoteSnapshot.of(context.currency(), chain.apply(context)).total();
    }
}
