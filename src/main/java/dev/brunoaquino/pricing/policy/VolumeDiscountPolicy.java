package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.DomainException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class VolumeDiscountPolicy implements PricingPolicy {

    public static final String NAME = "volume-discount";

    private final int threshold;
    private final BigDecimal rate;

    public VolumeDiscountPolicy(int threshold, BigDecimal rate) {
        if (threshold < 2) {
            throw new DomainException("Volume threshold must be at least 2.");
        }
        Objects.requireNonNull(rate, "Volume rate is required.");
        if (rate.signum() <= 0 || rate.compareTo(BigDecimal.ONE) >= 0) {
            throw new DomainException("Volume rate must be between 0 and 1.");
        }
        this.threshold = threshold;
        this.rate = rate;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
        List<Adjustment> adjustments = new ArrayList<>();
        for (CartLine line : context.cart().lines()) {
            if (line.quantity() < threshold) {
                continue;
            }
            adjustments.add(new Adjustment(
                    NAME,
                    "volume " + rate.toPlainString() + " off " + line.sku(),
                    line.lineTotal().percent(rate).negate()
            ));
        }
        return List.copyOf(adjustments);
    }
}
