package dev.brunoaquino.pricing.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Quote {

    private final QuoteId id;
    private final CustomerId customerId;
    private final Channel channel;
    private final RiskBand riskBand;
    private final String coupon;
    private final Cart cart;
    private final List<Adjustment> adjustments;
    private final Money total;
    private final Instant createdAt;

    private Quote(
            QuoteId id,
            CustomerId customerId,
            Channel channel,
            RiskBand riskBand,
            String coupon,
            Cart cart,
            List<Adjustment> adjustments,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.channel = Objects.requireNonNull(channel);
        this.riskBand = Objects.requireNonNull(riskBand);
        this.coupon = coupon;
        this.cart = Objects.requireNonNull(cart);
        this.adjustments = List.copyOf(Objects.requireNonNull(adjustments));
        this.createdAt = Objects.requireNonNull(createdAt);
        this.total = sum(cart.currency(), this.adjustments).requireNonNegative();
    }

    public static Quote open(
            QuoteId id,
            CustomerId customerId,
            Channel channel,
            RiskBand riskBand,
            String coupon,
            Cart cart,
            List<Adjustment> adjustments,
            Instant createdAt
    ) {
        return new Quote(id, customerId, channel, riskBand, coupon, cart, adjustments, createdAt);
    }

    private static Money sum(String currency, List<Adjustment> adjustments) {
        Money total = Money.zero(currency);
        for (Adjustment adjustment : adjustments) {
            total = total.plus(adjustment.amount());
        }
        return total;
    }

    public QuoteId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public Channel channel() {
        return channel;
    }

    public RiskBand riskBand() {
        return riskBand;
    }

    public Optional<String> coupon() {
        return Optional.ofNullable(coupon).filter(value -> !value.isBlank());
    }

    public Cart cart() {
        return cart;
    }

    public List<Adjustment> adjustments() {
        return adjustments;
    }

    public Money total() {
        return total;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
