package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Cart;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.DomainException;
import dev.brunoaquino.pricing.domain.Money;
import dev.brunoaquino.pricing.domain.RiskBand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolicyRulesTest {

    @Test
    void listPriceEmitsOneAdjustmentPerLine() {
        QuoteContext context = context(Channel.DIRECT, RiskBand.LOW, null, threeUnits());
        List<Adjustment> adjustments = new ListPricePolicy().apply(context, empty(context));
        assertThat(adjustments).hasSize(1);
        assertThat(adjustments.get(0).amount().amount()).isEqualByComparingTo("120.00");
    }

    @Test
    void volumeDiscountAppliesOnlyFromThreshold() {
        VolumeDiscountPolicy policy = new VolumeDiscountPolicy(3, new BigDecimal("0.05"));
        QuoteContext below = context(Channel.DIRECT, RiskBand.LOW, null, oneUnit());
        QuoteContext at = context(Channel.DIRECT, RiskBand.LOW, null, threeUnits());
        assertThat(policy.apply(below, empty(below))).isEmpty();
        assertThat(policy.apply(at, empty(at)).get(0).amount().amount()).isEqualByComparingTo("-6.00");
    }

    @Test
    void unknownCouponFailsClosed() {
        CouponPolicy policy = new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10")));
        QuoteContext context = context(Channel.DIRECT, RiskBand.LOW, "GHOST", oneUnit());
        QuoteSnapshot snapshot = QuoteSnapshot.of("BRL", List.of(
                new Adjustment("list-price", "list", Money.of("40.00", "BRL"))
        ));
        assertThatThrownBy(() -> policy.apply(context, snapshot))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("GHOST");
    }

    @Test
    void knownCouponCreditsPercentOfRunningTotal() {
        CouponPolicy policy = new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10")));
        QuoteContext context = context(Channel.DIRECT, RiskBand.LOW, "launch10", oneUnit());
        QuoteSnapshot snapshot = QuoteSnapshot.of("BRL", List.of(
                new Adjustment("list-price", "list", Money.of("40.00", "BRL"))
        ));
        assertThat(policy.apply(context, snapshot).get(0).amount().amount()).isEqualByComparingTo("-4.00");
    }

    @Test
    void riskSurchargeIsANoOpOnLow() {
        QuoteContext context = context(Channel.DIRECT, RiskBand.LOW, null, oneUnit());
        QuoteSnapshot snapshot = QuoteSnapshot.of("BRL", List.of(
                new Adjustment("list-price", "list", Money.of("40.00", "BRL"))
        ));
        assertThat(new RiskSurchargePolicy().apply(context, snapshot)).isEmpty();
    }

    @Test
    void highRiskAddsThreePercent() {
        QuoteContext context = context(Channel.DIRECT, RiskBand.HIGH, null, oneUnit());
        QuoteSnapshot snapshot = QuoteSnapshot.of("BRL", List.of(
                new Adjustment("list-price", "list", Money.of("40.00", "BRL"))
        ));
        assertThat(new RiskSurchargePolicy().apply(context, snapshot).get(0).amount().amount())
                .isEqualByComparingTo("1.20");
    }

    @Test
    void marketplaceTakesTwelvePercentDirectDoesNot() {
        QuoteSnapshot snapshot = QuoteSnapshot.of("BRL", List.of(
                new Adjustment("list-price", "list", Money.of("40.00", "BRL"))
        ));
        QuoteContext marketplace = context(Channel.MARKETPLACE, RiskBand.LOW, null, oneUnit());
        QuoteContext direct = context(Channel.DIRECT, RiskBand.LOW, null, oneUnit());
        assertThat(new ChannelFeePolicy().apply(marketplace, snapshot).get(0).amount().amount())
                .isEqualByComparingTo("4.80");
        assertThat(new ChannelFeePolicy().apply(direct, snapshot)).isEmpty();
    }

    private static QuoteSnapshot empty(QuoteContext context) {
        return QuoteSnapshot.of(context.currency(), List.of());
    }

    private static QuoteContext context(Channel channel, RiskBand risk, String coupon, Cart cart) {
        return QuoteContext.of("cust-1", channel, risk, coupon, cart);
    }

    private static Cart oneUnit() {
        return new Cart(List.of(new CartLine("SKU-100", 1, Money.of("40.00", "BRL"))));
    }

    private static Cart threeUnits() {
        return new Cart(List.of(new CartLine("SKU-100", 3, Money.of("40.00", "BRL"))));
    }
}
