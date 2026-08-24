package dev.brunoaquino.pricing.adapter.in.web;

import dev.brunoaquino.pricing.application.port.in.QuoteView;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record QuoteResponse(
        String id,
        String customerId,
        String channel,
        String riskBand,
        String coupon,
        List<Item> items,
        List<Adjustment> adjustments,
        BigDecimal total,
        String currency,
        Instant createdAt
) {

    public record Item(String sku, int quantity, BigDecimal unitPrice, String currency) {
    }

    public record Adjustment(String policy, String reason, BigDecimal amount, String currency) {
    }

    static QuoteResponse from(QuoteView view) {
        return new QuoteResponse(
                view.id(),
                view.customerId(),
                view.channel(),
                view.riskBand(),
                view.coupon(),
                view.items().stream()
                        .map(item -> new Item(item.sku(), item.quantity(), item.unitPrice(), item.currency()))
                        .toList(),
                view.adjustments().stream()
                        .map(item -> new Adjustment(item.policy(), item.reason(), item.amount(), item.currency()))
                        .toList(),
                view.total(),
                view.currency(),
                view.createdAt()
        );
    }
}
