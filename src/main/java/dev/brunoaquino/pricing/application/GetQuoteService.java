package dev.brunoaquino.pricing.application;

import dev.brunoaquino.pricing.application.port.in.GetQuoteUseCase;
import dev.brunoaquino.pricing.application.port.in.QuoteView;
import dev.brunoaquino.pricing.application.port.out.QuoteRepository;
import dev.brunoaquino.pricing.domain.QuoteId;
import dev.brunoaquino.pricing.domain.QuoteNotFoundException;

import java.util.Objects;

public class GetQuoteService implements GetQuoteUseCase {

    private final QuoteRepository quotes;

    public GetQuoteService(QuoteRepository quotes) {
        this.quotes = Objects.requireNonNull(quotes);
    }

    @Override
    public QuoteView get(QuoteId id) {
        return quotes.findById(id)
                .map(QuoteView::from)
                .orElseThrow(() -> new QuoteNotFoundException(id));
    }
}
