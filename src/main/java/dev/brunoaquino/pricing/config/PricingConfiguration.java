package dev.brunoaquino.pricing.config;

import dev.brunoaquino.pricing.adapter.out.persistence.InMemoryQuoteRepository;
import dev.brunoaquino.pricing.application.CheckoutService;
import dev.brunoaquino.pricing.application.GetQuoteService;
import dev.brunoaquino.pricing.application.PolicyChain;
import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.port.in.CheckoutUseCase;
import dev.brunoaquino.pricing.application.port.in.GetQuoteUseCase;
import dev.brunoaquino.pricing.application.port.out.QuoteRepository;
import dev.brunoaquino.pricing.policy.ChannelFeePolicy;
import dev.brunoaquino.pricing.policy.CouponPolicy;
import dev.brunoaquino.pricing.policy.ListPricePolicy;
import dev.brunoaquino.pricing.policy.RiskSurchargePolicy;
import dev.brunoaquino.pricing.policy.VolumeDiscountPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;

@Configuration
public class PricingConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    QuoteRepository quoteRepository() {
        return new InMemoryQuoteRepository();
    }

    @Bean
    PolicyChain policyChain() {
        List<PricingPolicy> policies = List.of(
                new ListPricePolicy(),
                new VolumeDiscountPolicy(3, new BigDecimal("0.05")),
                new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10"))),
                new RiskSurchargePolicy(),
                new ChannelFeePolicy()
        );
        return new PolicyChain(policies);
    }

    @Bean
    CheckoutUseCase checkoutUseCase(PolicyChain policies, QuoteRepository quotes, Clock clock) {
        return new CheckoutService(policies, quotes, clock);
    }

    @Bean
    GetQuoteUseCase getQuoteUseCase(QuoteRepository quotes) {
        return new GetQuoteService(quotes);
    }
}
