# Amazon E-commerce LLD — Design Notes

## Domain model

- **User** owns delivery addresses and has a cart.
- **Product** represents a catalog item and category.
- **Cart** contains **CartItem** entries and calculates the checkout total.
- **Inventory** tracks available and reserved quantities for a product.
- **Order** contains **OrderItem** entries, a delivery address, a status, and a **Payment**.
- **Payment** records the selected payment method, amount, status, and result message.

## Main collaborators

| Component | Responsibility |
|---|---|
| `ProductCatalog` | Product catalog operations |
| `CartService` | Cart operations |
| `InventoryService` | Stock availability and reservation lifecycle |
| `OrderService` | Coordinates checkout, cancellation, tracking, and order status changes |
| `OrderRepository` | Stores and retrieves orders in memory |
| `PaymentFactory` | Maps a payment method to a strategy implementation |
| `PaymentStrategy` | Contract for payment and refund behavior |

## Checkout sequence

1. Retrieve the user's cart and reject an empty cart.
2. Resolve the selected delivery address.
3. Convert cart contents into requested product quantities and order items.
4. Ask the inventory service to reserve all requested quantities.
5. Create the order and payment records.
6. Resolve and execute the selected payment strategy.
7. If payment fails, mark the payment/order as failed, save the failed order, release the stock reservation, and stop checkout.
8. If payment succeeds, commit the reservation, save the order, and clear the cart.

For cash on delivery, the payment remains pending until delivery collection is recorded.

## Cancellation sequence

The current implementation checks whether the order is in a cancellable state. If a successful payment exists, it requests a refund through the selected payment strategy. It then restocks the order items and marks the order cancelled.

## Important implementation boundaries

- The repository is an in-memory model; it does not provide durable storage.
- Synchronization in `InventoryService` protects its in-memory inventory operations within this process only.
- A real service would need transactional persistence, idempotency, durable payment integration, authorization, and carefully defined failure recovery.
- The current payment strategies are simulations and should not be represented as real gateway integrations.
