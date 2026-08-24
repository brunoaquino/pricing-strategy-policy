package dev.brunoaquino.pricing.policy;

import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.CartLine;

import java.util.ArrayList;
import java.util.List;

public final class ListPricePolicy implements PricingPolicy {

    public static final String NAME = "list-price";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
        List<Adjustment> adjustments = new ArrayList<>();
        for (CartLine line : context.cart().lines()) {
            adjustments.add(new Adjustment(
                    NAME,
                    "list price " + line.sku(),
                    line.lineTotal()
            ));
        }
        return List.copyOf(adjustments);
    }
}
