package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.DomainException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class CouponPolicy implements PricingPolicy {

    public static final String NAME = "coupon";

    private final Map<String, BigDecimal> catalog;

    public CouponPolicy(Map<String, BigDecimal> catalog) {
        Objects.requireNonNull(catalog, "Coupon catalog is required.");
        this.catalog = Map.copyOf(catalog);
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
        return context.couponCode()
                .map(code -> applyCoupon(code, current))
                .orElseGet(List::of);
    }

    private List<Adjustment> applyCoupon(String code, QuoteSnapshot current) {
        String key = code.toUpperCase(Locale.ROOT);
        BigDecimal rate = catalog.get(key);
        if (rate == null) {
            throw new DomainException("Unknown coupon " + key + ".");
        }
        if (current.total().amount().signum() <= 0) {
            return List.of();
        }
        return List.of(new Adjustment(
                NAME,
                "coupon " + key,
                current.total().percent(rate).negate()
        ));
    }
}
