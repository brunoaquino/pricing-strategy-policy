package dev.brunoaquino.pricing.adapter.in.web;

import dev.brunoaquino.pricing.application.port.in.CheckoutUseCase;
import dev.brunoaquino.pricing.application.port.in.GetQuoteUseCase;
import dev.brunoaquino.pricing.application.port.in.QuoteView;
import dev.brunoaquino.pricing.domain.QuoteId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Objects;

@RestController
@RequestMapping("/v1/quotes")
public class QuoteController {

    private final CheckoutUseCase checkout;
    private final GetQuoteUseCase getQuote;

    public QuoteController(CheckoutUseCase checkout, GetQuoteUseCase getQuote) {
        this.checkout = Objects.requireNonNull(checkout);
        this.getQuote = Objects.requireNonNull(getQuote);
    }

    @PostMapping
    ResponseEntity<QuoteResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        QuoteView view = checkout.checkout(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(view.id())
                .toUri();
        return ResponseEntity.created(location).body(QuoteResponse.from(view));
    }

    @GetMapping("/{id}")
    QuoteResponse get(@PathVariable String id) {
        return QuoteResponse.from(getQuote.get(QuoteId.of(id)));
    }
}
