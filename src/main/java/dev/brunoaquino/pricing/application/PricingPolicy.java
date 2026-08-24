package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.domain.Adjustment;

import java.util.List;

/**
 * One swappable pricing, risk, or routing rule. Checkout never names
 * an implementation. A policy that does not apply returns an empty list.
 */
public interface PricingPolicy {

    String name();

    List<Adjustment> apply(QuoteContext context, QuoteSnapshot current);
}
