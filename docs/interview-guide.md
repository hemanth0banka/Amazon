# Interview Guide — Amazon E-commerce LLD

Use this document to explain the design and discuss trade-offs. The implementation is an in-memory LLD exercise; be clear about that boundary.

## A concise project introduction

"This Java project models a simplified e-commerce checkout and order lifecycle. It separates cart, inventory, order, catalog, and payment responsibilities. The checkout flow reserves inventory before attempting payment, then either releases the reservation on failure or commits it on success."

## Where to start in the code

1. `services/OrderService.java` — the use-case coordinator.
2. `services/InventoryService.java` — stock reservation, release, commit, and restock.
3. `services/PaymentStrategy.java` and its implementations — interchangeable payment behavior.
4. `services/PaymentFactory.java` — strategy selection.
5. `repositories/OrderRepository.java` — current in-memory order storage.
6. `dtos/Order.java`, `dtos/Payment.java`, and `dtos/Inventory.java` — core domain state.

## Questions worth preparing for

### Why use the Strategy pattern for payments?

Each payment method implements the same `PaymentStrategy` contract. This keeps payment-specific behavior behind a common interface and makes the checkout coordinator depend on the abstraction.

### What is the role of PaymentFactory?

It selects a concrete strategy for a `PaymentMethod`. In this implementation it is a simple factory using a switch statement; it is not a framework-based dependency injection container.

### Why reserve inventory before payment?

It checks and reserves the requested stock before charging. If payment fails, the current flow releases the reservation. This avoids proceeding with a payment when stock is already unavailable.

### Does synchronized inventory make this production-safe?

No. It coordinates access only within this single in-memory process. A multi-instance service needs database-level concurrency control or another shared atomic reservation mechanism.

### Is checkout transactional?

Not fully. The code has a compensating release when payment fails, but the in-memory order store and inventory are not part of a durable transaction. Process crashes and failures between steps need stronger recovery in a production system.

### What happens when payment fails?

The current flow marks the payment failed, marks the order as payment-failed, saves the order, releases the inventory reservation, and throws an exception.

### How would you evolve this design?

Discuss durable repositories, transaction boundaries, idempotency keys, payment gateway integration, an explicit order state machine, outbox/event delivery, observability, and tests. Separate what is implemented from what you would add.

## Be ready to discuss limitations honestly

- Storage is in-memory and not durable.
- Payment methods simulate behavior; no real gateway is integrated.
- There is no API, UI, authentication, deployment, or automated test suite in the current repository.
- Inventory synchronization is process-local.
- Order and payment failure recovery is not a complete distributed transaction design.

## A useful walkthrough

Trace one successful checkout, one insufficient-stock rejection, and one payment failure. For each, explain the order of calls and the state changes. Then explain what could go wrong if the process stops between two steps.
