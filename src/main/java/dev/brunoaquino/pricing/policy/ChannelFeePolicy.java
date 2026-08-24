package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Channel;

import java.math.BigDecimal;
import java.util.List;

/**
 * Routing as a policy: marketplace takes a cut. Direct does not.
 * Checkout does not switch on channel.
 */
public final class ChannelFeePolicy implements PricingPolicy {

    public static final String NAME = "channel-fee";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
        BigDecimal rate = rateFor(context.channel());
        if (rate.signum() == 0 || current.total().amount().signum() <= 0) {
            return List.of();
        }
        return List.of(new Adjustment(
                NAME,
                "channel " + context.channel().name(),
                current.total().percent(rate)
        ));
    }

    private static BigDecimal rateFor(Channel channel) {
        return switch (channel) {
            case DIRECT -> BigDecimal.ZERO;
            case MARKETPLACE -> new BigDecimal("0.12");
        };
    }
}
