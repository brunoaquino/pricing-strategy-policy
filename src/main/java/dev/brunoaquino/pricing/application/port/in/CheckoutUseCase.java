package dev.brunoaquino.pricing.application.port.in;

public interface CheckoutUseCase {

    QuoteView checkout(CheckoutCommand command);
}
