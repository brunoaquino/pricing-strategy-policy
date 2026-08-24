package dev.brunoaquino.pricing.application.port.in;

import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.RiskBand;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutCommand(
        String customerId,
        Channel channel,
        RiskBand riskBand,
        String coupon,
        List<Line> items
) {

    public record Line(String sku, int quantity, BigDecimal unitPrice, String currency) {
    }
}
