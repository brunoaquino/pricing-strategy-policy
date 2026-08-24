# ADR 0001 — Policy objects, not a fork in checkout

- Status: Accepted
- Date: 2026-08-24
- Decider: Bruno Carvalho de Aquino

## Context

Checkout here is one conversation: take a cart, emit a quote, persist it.
The rules that change the number — list price, volume, coupon, risk, channel
fee — change more often than that conversation. The usual decay is a growing
`if (channel == MARKETPLACE)` / `if (tipo == COUPON)` inside the use case.
Every new commercial rule then forks the path that finance, support, and
the API already agreed on.

I have seen the other extreme too: a "promotions engine" that nobody can
trace, with rules loaded from a blob and an order that only exists at
runtime. That is not swappable. That is opaque.

## Options considered

1. **Branch in checkout** — one method, a switch on channel / coupon / risk.
   Cheap for two variants. Unreadable at five. Tests have to reconstruct
   the whole use case to prove one rule.
2. **Classpath-scanned Spring `@Component` policies** — easy to add a class.
   Order becomes `@Order` soup. A missing bean is a silent no-op.
3. **Explicit `PricingPolicy` + `PolicyChain` wired in the composition
   root** — checkout applies a list. Each rule is a type. Order is a
   product decision written in one place.

## Decision

Use option 3.

- `CheckoutService` builds a cart, asks `PolicyChain`, persists a `Quote`.
  It does not name a policy class and does not switch on `Channel` or
  `RiskBand`.
- Each policy implements `PricingPolicy` and returns zero or more
  `Adjustment`s. A rule that does not apply is an empty list, not a
  boolean flag in checkout.
- The ordered list lives in `PricingConfiguration`. Changing order is
  changing the contract. `PolicyChainTest` shows volume-then-coupon is
  not coupon-then-volume.

`CheckoutPathDoesNotForkTest` is the acceptance test for this ADR: a
sixth policy (`staff-override`) is appended in the test. The use-case
class does not change. ArchUnit fails the build if `application/` starts
depending on `policy/`.

## Consequences

- A new commercial rule is a class + a line in the composition root +
  a unit test on that class. It is not a new `else if` in checkout.
- Policy order is deliberate. Later policies see the running total.
  That is composition, not independence. Document the order; do not
  pretend the chain is commutative.
- This is not a promotions DSL, not tax, not fulfillment. Those are
  other conversations (`checkout-fulfillment-pipeline` is a different
  thesis).
- I would still write a plain `if` for an invariant that will not grow
  (paid vs cancelled). Strategy is for rules that product will keep
  adding.
