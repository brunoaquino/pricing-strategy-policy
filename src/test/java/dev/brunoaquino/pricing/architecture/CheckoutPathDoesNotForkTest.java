package dev.brunoaquino.pricing.architecture;

import dev.brunoaquino.pricing.adapter.out.persistence.InMemoryQuoteRepository;
import dev.brunoaquino.pricing.application.CheckoutService;
import dev.brunoaquino.pricing.application.PolicyChain;
import dev.brunoaquino.pricing.application.PricingPolicy;
import dev.brunoaquino.pricing.application.QuoteContext;
import dev.brunoaquino.pricing.application.QuoteSnapshot;
import dev.brunoaquino.pricing.application.port.in.CheckoutCommand;
import dev.brunoaquino.pricing.application.port.in.QuoteView;
import dev.brunoaquino.pricing.domain.Adjustment;
import dev.brunoaquino.pricing.domain.Channel;
import dev.brunoaquino.pricing.domain.RiskBand;
import dev.brunoaquino.pricing.policy.ChannelFeePolicy;
import dev.brunoaquino.pricing.policy.CouponPolicy;
import dev.brunoaquino.pricing.policy.ListPricePolicy;
import dev.brunoaquino.pricing.policy.RiskSurchargePolicy;
import dev.brunoaquino.pricing.policy.VolumeDiscountPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The proof the README claims: a sixth policy is appended to the chain.
 * CheckoutService is constructed the same way. Its source still does not
 * name a policy type or switch on channel / risk.
 */
class CheckoutPathDoesNotForkTest {

    private static final Path CHECKOUT_SOURCE = Path.of(
            "src/main/java/dev/brunoaquino/pricing/application/CheckoutService.java"
    );

    @Test
    void checkoutSourceDoesNotBranchOnPolicyType() throws Exception {
        String source = Files.readString(CHECKOUT_SOURCE);
        assertThat(source)
                .doesNotContain("instanceof")
                .doesNotContain("switch")
                .doesNotContain("if (tipo")
                .doesNotContain("ListPricePolicy")
                .doesNotContain("VolumeDiscountPolicy")
                .doesNotContain("CouponPolicy")
                .doesNotContain("RiskSurchargePolicy")
                .doesNotContain("ChannelFeePolicy")
                .doesNotContain("RiskBand.")
                .doesNotContain("Channel.");
    }

    @Test
    void addingAPolicyDoesNotChangeTheCheckoutClass() {
        CheckoutService baseline = checkout(productionChain());
        CheckoutService withStaff = checkout(chainPlusStaff());

        assertThat(baseline.getClass()).isEqualTo(CheckoutService.class);
        assertThat(withStaff.getClass()).isEqualTo(baseline.getClass());

        QuoteView regular = withStaff.checkout(command("cust-1"));
        QuoteView staff = withStaff.checkout(command("staff-1"));

        assertThat(regular.adjustments())
                .extracting(QuoteView.AdjustmentView::policy)
                .doesNotContain(StaffOverridePolicy.NAME);
        assertThat(staff.adjustments())
                .extracting(QuoteView.AdjustmentView::policy)
                .containsExactly(
                        ListPricePolicy.NAME,
                        StaffOverridePolicy.NAME
                );
        assertThat(staff.total()).isEqualByComparingTo("32.00");
        assertThat(regular.total()).isEqualByComparingTo("40.00");
    }

    private static CheckoutService checkout(PolicyChain chain) {
        return new CheckoutService(
                chain,
                new InMemoryQuoteRepository(),
                Clock.fixed(Instant.parse("2026-08-24T12:00:00Z"), ZoneOffset.UTC)
        );
    }

    private static PolicyChain productionChain() {
        return new PolicyChain(productionPolicies());
    }

    private static PolicyChain chainPlusStaff() {
        List<PricingPolicy> policies = new ArrayList<>(productionPolicies());
        policies.add(new StaffOverridePolicy());
        return new PolicyChain(policies);
    }

    private static List<PricingPolicy> productionPolicies() {
        return List.of(
                new ListPricePolicy(),
                new VolumeDiscountPolicy(3, new BigDecimal("0.05")),
                new CouponPolicy(Map.of("LAUNCH10", new BigDecimal("0.10"))),
                new RiskSurchargePolicy(),
                new ChannelFeePolicy()
        );
    }

    private static CheckoutCommand command(String customerId) {
        return new CheckoutCommand(
                customerId,
                Channel.DIRECT,
                RiskBand.LOW,
                null,
                List.of(new CheckoutCommand.Line("SKU-100", 1, new BigDecimal("40.00"), "BRL"))
        );
    }

    private static final class StaffOverridePolicy implements PricingPolicy {

        static final String NAME = "staff-override";

        @Override
        public String name() {
            return NAME;
        }

        @Override
        public List<Adjustment> apply(QuoteContext context, QuoteSnapshot current) {
            if (!context.customerId().value().startsWith("staff-")) {
                return List.of();
            }
            if (current.total().amount().signum() <= 0) {
                return List.of();
            }
            return List.of(new Adjustment(
                    NAME,
                    "staff 20% override",
                    current.total().percent(new BigDecimal("0.20")).negate()
            ));
        }
    }
}
