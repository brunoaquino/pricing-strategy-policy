# pricing-strategy-policy

Strategy / Policy for pricing, risk, or routing. The checkout path does not fork.

This repository is a Java 17 / Spring Boot service that quotes a cart. List
price, volume, coupon, risk surcharge, and channel fee are **policies**.
Checkout applies a chain. Adding a policy is a new class and a line in the
composition root — not another `if (tipo ==` in the use case.

Author: **Bruno Carvalho de Aquino** — Solutions Architect & Head of Architecture.

## Problem

A checkout method that knows every commercial rule becomes the place
nobody wants to touch. The path that should be stable — validate cart,
quote, persist — grows a switch on channel, coupon, risk band, and
"just this campaign". Tests then reconstruct the whole use case to
prove one percentage.

The useful move is not a promotions platform. It is a **policy
interface** and an **ordered chain**. Checkout stays one conversation.
The rules that change the number become types you can compose and
replace.

## Constraints

- Java 17. Spring Boot 3.5. Maven. One module.
- Domain, application, and policies have **no** Spring annotations.
  Wiring and policy order live in `config/`.
- Persistence is an adapter. The default store is in-memory on purpose.
- No invented conversion lift, no "reduced chargebacks by N%". The
  numbers in tests are arithmetic on a cart, not business metrics.
- CI must compile and test on Temurin 17, the language the README claims.

## Shape

```text
            HTTP  /v1/quotes
                    |
                    v
            inbound adapter
                    |
                    v
            CheckoutService -----> PolicyChain
                    |                    |
                    |                    +-- list-price
                    |                    +-- volume-discount
                    |                    +-- coupon
                    |                    +-- risk-surcharge
                    |                    +-- channel-fee
                    v
            QuoteRepository (port)
                    |
                    v
         persistence adapter
           (in-memory record)
```

```
dev.brunoaquino.pricing
  domain/                 cart, money, quote, adjustment
  application/            CheckoutService, PolicyChain, PricingPolicy
  policy/                 one class per rule
  adapter/in/web          Spring MVC
  adapter/out/persistence InMemory + QuoteRecord mapping
  config/                 composition root — the only place that lists policies
```

ArchUnit (`PolicyArchitectureTest`) fails the build if `application/`
depends on `policy/`. Checkout cannot name `ListPricePolicy` even by
accident.

`CheckoutPathDoesNotForkTest` appends a sixth policy in the test
(`staff-override`) and runs the same `CheckoutService`. The source of
checkout is also asserted: no `switch`, no `instanceof`, no policy
class name.

## Policies

| Policy | When it applies | Effect |
|---|---|---|
| `list-price` | always | + quantity × unit price per line |
| `volume-discount` | line quantity ≥ 3 | − 5% of that line |
| `coupon` | known code (`LAUNCH10`) | − 10% of the running total; unknown code fails |
| `risk-surcharge` | `MEDIUM` / `HIGH` | + 1% / + 3% of the running total; `LOW` is a no-op |
| `channel-fee` | `MARKETPLACE` | + 12% of the running total; `DIRECT` is a no-op |

Order is the product contract. Later policies see the running total.
Volume-then-coupon is not coupon-then-volume — `PolicyChainTest` locks
that (`102.60` vs `102.00` on a 3 × 40.00 cart). Change the order in
`PricingConfiguration`, not inside checkout.

Worked example, 3 × 40.00 BRL, `LAUNCH10`, `DIRECT`, `LOW`:

```
list-price         +120.00
volume-discount      -6.00
coupon              -11.40
──────────────────────────
total               102.60
```

## HTTP

```
POST /v1/quotes
GET  /v1/quotes/{id}
GET  /actuator/health
```

```bash
curl -sS -X POST http://localhost:8080/v1/quotes \
  -H 'content-type: application/json' \
  -d '{
    "customerId": "cust-1",
    "channel": "DIRECT",
    "riskBand": "LOW",
    "coupon": "LAUNCH10",
    "items": [{"sku": "SKU-100", "quantity": 3, "unitPrice": 40.00, "currency": "BRL"}]
  }'
```

## Run

```bash
./mvnw test
./mvnw spring-boot:run
```

Use-case tests construct `CheckoutService` + `PolicyChain` +
`InMemoryQuoteRepository` and a fixed `Clock`. They do not start Spring.
The HTTP test does, because that is the adapter under test.

## When I would still write an if

Decision record: [`docs/adr/0001-policy-not-checkout-fork.md`](docs/adr/0001-policy-not-checkout-fork.md).

I would keep a plain branch when the variants will not grow — an
invariant such as "paid orders are not cancelled". I would not keep one
when product will add a sixth commercial rule next quarter.

I would not:

- scan `@Component` policies and hope `@Order` is the contract
- hide the chain in a YAML DSL nobody can step through
- put `if (channel == MARKETPLACE)` in `CheckoutService`
- claim this lab moved revenue. It quotes a cart.

## What this repository is not

- **Not a promotions engine.** Five policies and a catalog of one coupon.
- **Not tax, not FX, not installment interest.** Those are other policies
  if a real system needs them — same interface, same checkout.
- **Not fulfillment.** No pay, no ship, no compensation. That is
  `checkout-fulfillment-pipeline`.
- **Not a claim that Strategy beats a well-tested if.** It beats a
  checkout that keeps absorbing product rules.

## What I would not do

- I would not put `@Service` on a policy so Spring "discovers" the rule.
  Discovery loses order.
- I would not start with a rules engine because five percentages looked
  like a platform.
- I would not treat an unknown coupon as a silent no-op. Fail closed.
- I would not invent a conversion or chargeback metric for the README.

## License

Apache License 2.0. See [LICENSE](LICENSE).
