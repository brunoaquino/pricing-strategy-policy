package dev.brunoaquino.pricing.domain;

public record Adjustment(String policy, String reason, Money amount) {

    public Adjustment {
        if (policy == null || policy.isBlank()) {
            throw new DomainException("Adjustment policy is required.");
        }
        if (reason == null || reason.isBlank()) {
            throw new DomainException("Adjustment reason is required.");
        }
        if (amount == null) {
            throw new DomainException("Adjustment amount is required.");
        }
        policy = policy.trim();
        reason = reason.trim();
    }
}
