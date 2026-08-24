package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.DomainException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Ordered composition of policies. Order is the product contract and
 * lives in the composition root, not inside checkout.
 */
public final class PolicyChain {

    private final List<PricingPolicy> policies;

    public PolicyChain(List<PricingPolicy> policies) {
        Objects.requireNonNull(policies, "Policies are required.");
        if (policies.isEmpty()) {
            throw new DomainException("A checkout needs at least one pricing policy.");
        }
        this.policies = List.copyOf(policies);
    }

    public List<PricingPolicy> policies() {
        return policies;
    }

    public List<Adjustment> apply(QuoteContext context) {
        Objects.requireNonNull(context, "Quote context is required.");
        List<Adjustment> applied = new ArrayList<>();
        for (PricingPolicy policy : policies) {
            QuoteSnapshot snapshot = QuoteSnapshot.of(context.currency(), applied);
            applied.addAll(policy.apply(context, snapshot));
        }
        return List.copyOf(applied);
    }
}
