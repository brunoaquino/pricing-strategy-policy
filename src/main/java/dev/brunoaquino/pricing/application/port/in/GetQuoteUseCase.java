package dev.brunoaquino.pricing.application.port.in;

import dev.brunoaquino.pricing.domain.QuoteId;

public interface GetQuoteUseCase {

    QuoteView get(QuoteId id);
}
