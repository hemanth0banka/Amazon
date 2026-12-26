# Amazon E-commerce LLD

A Java low-level design exercise that models core e-commerce order flows: product catalog, shopping cart, inventory reservation, checkout, payment selection, order lifecycle, cancellation, and order history.

> **Scope:** This repository is an object-oriented design exercise. It currently uses in-memory data structures and simulated payment strategies; it is not a production e-commerce application or a deployable service.

## What the design covers

- **Catalog and cart:** products, cart items, quantity updates, and cart totals.
- **Inventory:** stock availability, reservation, reservation release, commit, and restocking.
- **Checkout:** validates the cart, resolves the delivery address, reserves stock, processes payment, and records an order.
- **Payments:** credit-card, UPI, and cash-on-delivery strategy implementations.
- **Order lifecycle:** order tracking, order history, cancellation, status transitions, and COD collection.

## Design patterns and principles

| Pattern / principle | Where it appears | Why it is used |
|---|---|---|
| Strategy | `PaymentStrategy`, `CreditCardPayment`, `UpiPayment`, `CashOnDeliveryPayment` | Keeps payment behavior behind a common contract. |
| Simple Factory | `PaymentFactory` | Selects a payment strategy from the requested payment method. |
| Repository-style abstraction | `OrderRepository` | Separates order storage operations from checkout logic. |
| Separation of concerns | `CartService`, `InventoryService`, `OrderService`, `ProductCatalog` | Keeps catalog, cart, inventory, and order responsibilities distinct. |
| Dependency injection | `OrderService` constructor | Makes its collaborating services explicit. |

## High-level checkout flow

```mermaid
flowchart TD
    A[Customer requests checkout] --> B[Load cart]
    B --> C{Cart empty?}
    C -- Yes --> X[Reject checkout]
    C -- No --> D[Build requested item quantities]
    D --> E[Reserve inventory]
    E --> F{Stock available?}
    F -- No --> Y[Reject checkout]
    F -- Yes --> G[Create order and payment]
    G --> H[PaymentFactory selects strategy]
    H --> I[Execute payment]
    I --> J{Payment successful?}
    J -- No --> K[Record failed payment and release reservation]
    J -- Yes --> L[Commit inventory reservation]
    L --> M[Save order and clear cart]
```

## Project structure

```text
.
├── dtos/          # Domain data objects: Product, Cart, Order, Payment, User, etc.
├── enums/         # Category, order status, payment method and payment status
├── repositories/  # OrderRepository
└── services/      # Cart, inventory, catalog, order and payment behavior
```

## Key design decisions

- Payment implementations share the `PaymentStrategy` contract, so checkout does not need payment-specific branching for each provider.
- Inventory reservation is separated from committing or releasing a reservation. This makes the intended checkout sequence explicit.
- `OrderService` coordinates the use cases while delegating cart, inventory, persistence, and payment responsibilities.
- Monetary values use `BigDecimal` rather than floating-point primitives.

## Current limitations

This is intentionally a focused LLD model, not a complete Amazon clone.

- `OrderRepository` and inventory are in-memory; data is lost when the process exits.
- Payment classes simulate outcomes; no real payment gateway or card/UPI integration exists.
- There is no HTTP API, UI, database, authentication flow, or deployment configuration.
- The checkout flow is not backed by a database transaction or a distributed-saga implementation.
- Automated tests and a runnable application entry point are not included yet.

## Reviewing the code

A useful starting point is `services/OrderService.java`, followed by `services/InventoryService.java` and the payment strategy classes. These show the main checkout orchestration and its collaborators.

## Future improvements

1. Add unit tests for successful checkout, insufficient stock, payment failure, cancellation, refunds, and invalid status transitions.
2. Introduce a build tool and a small runnable demo.
3. Add persistence behind repository interfaces.
4. Strengthen order-state validation and error handling.
5. Add concurrency and transaction tests around inventory reservation.

## Documentation

- [Architecture and design notes](docs/architecture.md)
- [Interview guide](docs/interview-guide.md)
