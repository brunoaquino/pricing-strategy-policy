package dev.brunoaquino.pricing.adapter.out.persistence;

import dev.brunoaquino.pricing.application.port.out.QuoteRepository;
import dev.brunoaquino.pricing.domain.Quote;
import dev.brunoaquino.pricing.domain.QuoteId;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Persistence adapter with no database. The port stays the same if this
 * becomes a JPA adapter later.
 */
public class InMemoryQuoteRepository implements QuoteRepository {

    private final ConcurrentMap<UUID, QuoteRecord> store = new ConcurrentHashMap<>();

    @Override
    public void save(Quote quote) {
        store.put(quote.id().value(), QuoteRecord.from(quote));
    }

    @Override
    public Optional<Quote> findById(QuoteId id) {
        return Optional.ofNullable(store.get(id.value())).map(QuoteRecord::toDomain);
    }
}
