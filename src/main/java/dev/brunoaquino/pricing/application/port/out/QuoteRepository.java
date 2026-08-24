package dev.brunoaquino.pricing.application.port.out;

import dev.brunoaquino.pricing.domain.Quote;
import dev.brunoaquino.pricing.domain.QuoteId;

import java.util.Optional;

public interface QuoteRepository {

    void save(Quote quote);

    Optional<Quote> findById(QuoteId id);
}
