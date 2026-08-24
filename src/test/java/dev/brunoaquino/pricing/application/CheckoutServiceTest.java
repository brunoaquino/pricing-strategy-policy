package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.adapter.out.persistence.InMemoryQuoteRepository;
import dev.brunoaquino.pricing.application.port.in.CheckoutCommand;
import dev.brunoaquino.pricing.application.port.in.QuoteView;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.QuoteId;
import dev.brunoaquino.pricing.domain.QuoteNotFoundException;
import dev.brunoaquino.pricing.domain.RiskBand;
import dev.brunoaquino.pricing.policy.ChannelFeePolicy;
import dev.brunoaquino.pricing.policy.CouponPolicy;
import dev.brunoaquino.pricing.policy.ListPricePolicy;
import dev.brunoaquino.pricing.policy.RiskSurchargePolicy;
import dev.brunoaquino.pricing.policy.VolumeDiscountPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CheckoutServiceTest {

    private final InMemoryQuoteRepository quotes = new InMemoryQuoteRepository();
    private final CheckoutService checkout = new CheckoutService(
            productionChain(),
            quotes,
            Clock.fixed(Instant.parse("2026-08-24T12:00:00Z"), ZoneOffset.UTC)
    );
    private final GetQuoteService getQuote = new GetQuoteService(quotes);

    @Test
    void quotesListPriceThenVolumeThenCoupon() {
        QuoteView view = checkout.checkout(command(
                Channel.DIRECT,
                RiskBand.LOW,
                "LAUNCH10",
                3
        ));
        assertThat(view.adjustments())
                .extracting(QuoteView.AdjustmentView::policy)
                .containsExactly(ListPricePolicy.NAME, VolumeDiscountPolicy.NAME, CouponPolicy.NAME);
        assertThat(view.total()).isEqualByComparingTo("102.60");
    }

    @Test
    void highRiskMarketplaceComposesOnTheRunningTotal() {
        QuoteView view = checkout.checkout(command(Channel.MARKETPLACE, RiskBand.HIGH, null, 1));
        assertThat(view.adjustments())
                .extracting(QuoteView.AdjustmentView::policy)
                .containsExactly(ListPricePolicy.NAME, RiskSurchargePolicy.NAME, ChannelFeePolicy.NAME);
        assertThat(view.total()).isEqualByComparingTo("46.14");
    }

    @Test
    void persistedQuoteIsTheSameView() {
        QuoteView created = checkout.checkout(command(Channel.DIRECT, RiskBand.LOW, null, 1));
        QuoteView loaded = getQuote.get(QuoteId.of(created.id()));
        assertThat(loaded.total()).isEqualByComparingTo(created.total());
        assertThat(loaded.adjustments()).isEqualTo(created.adjustments());
    }

    @Test
    void unknownQuoteFails() {
        assertThatThrownBy(() -> getQuote.get(QuoteId.of("00000000-0000-0000-0000-000000000000")))
                .isInstanceOf(QuoteNotFoundException.class);
    }

    private static PolicyChain productionChain() {
        return new PolicyChain(List.of(
                new ListPricePolicy(),
                new VolumeDiscountPolicy(3, new BigDecimal("0.05")),
                new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10"))),
                new RiskSurchargePolicy(),
                new ChannelFeePolicy()
        ));
    }

    private static CheckoutCommand command(Channel channel, RiskBand risk, String coupon, int quantity) {
        return new CheckoutCommand(
                "cust-1",
                channel,
                risk,
                coupon,
                List.of(new CheckoutCommand.Line("SKU-100", quantity, new BigDecimal("40.00"), "BRL"))
        );
    }
}
