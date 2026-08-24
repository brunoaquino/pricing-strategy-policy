package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.application.port.in.CheckoutCommand;
import dev.brunoaquino.pricing.application.port.in.CheckoutUseCase;
import dev.brunoaquino.pricing.application.port.in.QuoteView;
import dev.brunoaquino.pricing.application.port.out.QuoteRepository;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Cart;
import dev.brunoaquino.pricing.domain.CartLine;
import dev.brunoaquino.pricing.domain.DomainException;
import dev.brunoaquino.pricing.domain.Money;
import dev.brunoaquino.pricing.domain.Quote;
import dev.brunoaquino.pricing.domain.QuoteId;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * The checkout path is fixed: build a cart, apply the policy chain, persist
 * the quote. Adding a policy is a composition-root change, not a fork here.
 */
public class CheckoutService implements CheckoutUseCase {

    private final PolicyChain policies;
    private final QuoteRepository quotes;
    private final Clock clock;

    public CheckoutService(PolicyChain policies, QuoteRepository quotes, Clock clock) {
        this.policies = Objects.requireNonNull(policies);
        this.quotes = Objects.requireNonNull(quotes);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public QuoteView checkout(CheckoutCommand command) {
        if (command == null || command.items() == null || command.items().isEmpty()) {
            throw new DomainException("A checkout needs at least one item.");
        }
        Cart cart = new Cart(command.items().stream().map(this::line).toList());
        QuoteContext context = QuoteContext.of(
                command.customerId(),
                command.channel(),
                command.riskBand(),
                command.coupon(),
                cart
        );
        List<Adjustment> adjustments = policies.apply(context);
        Instant now = Instant.now(clock);
        Quote quote = Quote.open(
                QuoteId.newId(),
                context.customerId(),
                context.channel(),
                context.riskBand(),
                context.couponCode().orElse(null),
                cart,
                adjustments,
                now
        );
        quotes.save(quote);
        return QuoteView.from(quote);
    }

    private CartLine line(CheckoutCommand.Line item) {
        return new CartLine(
                item.sku(),
                item.quantity(),
                new Money(item.unitPrice(), item.currency())
        );
    }
}
