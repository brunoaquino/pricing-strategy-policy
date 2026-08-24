package dev.brunoaquino.pricing.adapter.in.web;

import dev.brunoaquino.pricing.application.port.in.CheckoutCommand;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.RiskBand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutRequest(
        @NotBlank String customerId,
        @NotNull Channel channel,
        @NotNull RiskBand riskBand,
        String coupon,
        @NotEmpty @Valid List<Item> items
) {

    public record Item(
            @NotBlank String sku,
            @Positive int quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
            @NotBlank String currency
    ) {
    }

    CheckoutCommand toCommand() {
        List<CheckoutCommand.Line> lines = items.stream()
                .map(item -> new CheckoutCommand.Line(item.sku(), item.quantity(), item.unitPrice(), item.currency()))
                .toList();
        return new CheckoutCommand(customerId, channel, riskBand, coupon, lines);
    }
}
