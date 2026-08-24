package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.domain.Cart;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.CustomerId;
import dev.brunoaquino.pricing.domain.DomainException;
import dev.brunoaquino.pricing.domain.RiskBand;

import java.util.Objects;
import java.util.Optional;

public record QuoteContext(
        CustomerId customerId,
        Channel channel,
        RiskBand riskBand,
        String coupon,
        Cart cart
) {

    public QuoteContext {
        Objects.requireNonNull(customerId, "Customer is required.");
        Objects.requireNonNull(channel, "Channel is required.");
        Objects.requireNonNull(riskBand, "Risk band is required.");
        Objects.requireNonNull(cart, "Cart is required.");
        coupon = coupon == null ? "" : coupon.trim();
    }

    public Optional<String> couponCode() {
        return coupon.isBlank() ? Optional.empty() : Optional.of(coupon);
    }

    public String currency() {
        return cart.currency();
    }

    public static QuoteContext of(
            String customerId,
            Channel channel,
            RiskBand riskBand,
            String coupon,
            Cart cart
    ) {
        if (channel == null) {
            throw new DomainException("Channel is required.");
        }
        if (riskBand == null) {
            throw new DomainException("Risk band is required.");
        }
        return new QuoteContext(new CustomerId(customerId), channel, riskBand, coupon, cart);
    }
}
