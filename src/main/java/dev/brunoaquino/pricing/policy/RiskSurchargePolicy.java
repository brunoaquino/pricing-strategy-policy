package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.RiskBand;

import java.math.BigDecimal;
import java.util.List;

public final class RiskSurchargePolicy implements PricingPolicy {

    public static final String NAME = "risk-surcharge";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
        BigDecimal rate = rateFor(context.riskBand());
        if (rate.signum() == 0 || current.total().amount().signum() <= 0) {
            return List.of();
        }
        return List.of(new Adjustment(
                NAME,
                "risk band " + context.riskBand().name(),
                current.total().percent(rate)
        ));
    }

    private static BigDecimal rateFor(RiskBand band) {
        return switch (band) {
            case LOW -> BigDecimal.ZERO;
            case MEDIUM -> new BigDecimal("0.01");
            case HIGH -> new BigDecimal("0.03");
        };
    }
}
