package dev.brunoaquino.pricing.adapter.out.persistence;

import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Cart;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.CustomerId;
import dev.brunoaquino.pricing.domain.Money;
import dev.brunoaquino.pricing.domain.Quote;
import dev.brunoaquino.pricing.domain.QuoteId;
import dev.brunoaquino.pricing.domain.RiskBand;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

record QuoteRecord(
        UUID id,
        String customerId,
        Channel channel,
        RiskBand riskBand,
        String coupon,
        List<LineRecord> lines,
        List<AdjustmentRecord> adjustments,
        Instant createdAt
) {

    record LineRecord(String sku, int quantity, BigDecimal unitPrice, String currency) {
    }

    record AdjustmentRecord(String policy, String reason, BigDecimal amount, String currency) {
    }

    static QuoteRecord from(Quote quote) {
        return new QuoteRecord(
                quote.id().value(),
                quote.customerId().value(),
                quote.channel(),
                quote.riskBand(),
                quote.coupon().orElse(null),
                quote.cart().lines().stream().map(QuoteRecord::line).toList(),
                quote.adjustments().stream().map(QuoteRecord::adjustment).toList(),
                quote.createdAt()
        );
    }

    Quote toDomain() {
        List<CartLine> cartLines = lines.stream()
                .map(line -> new CartLine(line.sku(), line.quantity(), new Money(line.unitPrice(), line.currency())))
                .toList();
        List<Adjustment> domainAdjustments = adjustments.stream()
                .map(item -> new Adjustment(item.policy(), item.reason(), new Money(item.amount(), item.currency())))
                .toList();
        return Quote.open(
                new QuoteId(id),
                new CustomerId(customerId),
                channel,
                riskBand,
                coupon,
                new Cart(cartLines),
                domainAdjustments,
                createdAt
        );
    }

    private static LineRecord line(CartLine line) {
        return new LineRecord(
                line.sku(),
                line.quantity(),
                line.unitPrice().amount(),
                line.unitPrice().currency()
        );
    }

    private static AdjustmentRecord adjustment(Adjustment adjustment) {
        return new AdjustmentRecord(
                adjustment.policy(),
                adjustment.reason(),
                adjustment.amount().amount(),
                adjustment.amount().currency()
        );
    }
}
