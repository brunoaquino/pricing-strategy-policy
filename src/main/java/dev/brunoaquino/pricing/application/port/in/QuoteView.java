package dev.brunoaquino.pricing.application.port.in;

import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.Quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record QuoteView(
        String id,
        String customerId,
        String channel,
        String riskBand,
        String coupon,
        List<Line> items,
        List<AdjustmentView> adjustments,
        BigDecimal total,
        String currency,
        Instant createdAt
) {

    public record Line(String sku, int quantity, BigDecimal unitPrice, String currency) {
    }

    public record AdjustmentView(String policy, String reason, BigDecimal amount, String currency) {
    }

    public static QuoteView from(Quote quote) {
        List<Line> items = quote.cart().lines().stream()
                .map(QuoteView::line)
                .toList();
        List<AdjustmentView> adjustments = quote.adjustments().stream()
                .map(QuoteView::adjustment)
                .toList();
        return new QuoteView(
                quote.id().value().toString(),
                quote.customerId().value(),
                quote.channel().name(),
                quote.riskBand().name(),
                quote.coupon().orElse(null),
                items,
                adjustments,
                quote.total().amount(),
                quote.total().currency(),
                quote.createdAt()
        );
    }

    private static Line line(CartLine item) {
        return new Line(
                item.sku(),
                item.quantity(),
                item.unitPrice().amount(),
                item.unitPrice().currency()
        );
    }

    private static AdjustmentView adjustment(Adjustment adjustment) {
        return new AdjustmentView(
                adjustment.policy(),
                adjustment.reason(),
                adjustment.amount().amount(),
                adjustment.amount().currency()
        );
    }
}
