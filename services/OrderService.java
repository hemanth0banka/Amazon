package services;

import dtos.*;
import enums.*;
import repositories.OrderRepository;
import java.math.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderService {
    private CartService cartService;
    private InventoryService inventoryService;
    private OrderRepository orderRepository;

    private AtomicInteger orderCounter = new AtomicInteger(1000);
    private AtomicInteger paymentCounter = new AtomicInteger(5000);

    public OrderService(CartService cartService,
                        InventoryService inventoryService,
                        OrderRepository orderRepository) {
        this.cartService = cartService;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
    }

    public Order placeOrder(User user, String addressId, PaymentMethod paymentMethod) {
        Cart cart = cartService.getCart(user.getId());
        if (cart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Address address = user.getAddress(addressId);
        Map<String, CartItem> cartItems = cart.getItems();
        Map<String, Integer> requestedItems = new HashMap<>();
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems.values()) {
            Product product = cartItem.getProduct();
            requestedItems.put(product.getId(), cartItem.getQuantity());
            orderItems.add(new OrderItem(product, cartItem.getQuantity()));
        }

        BigDecimal totalAmount = cart.getTotalAmount();
        boolean reserved = inventoryService.reserveStock(requestedItems);
        if (!reserved) {
            throw new RuntimeException("Insufficient inventory. Order cannot be placed.");
        }

        String orderId = "ORD-" + orderCounter.incrementAndGet();
        Order order = new Order(orderId, user.getId(), address, orderItems, totalAmount);
        Payment payment = new Payment(
                "PAY-" + paymentCounter.incrementAndGet(), totalAmount, paymentMethod);
        order.setPayment(payment);

        PaymentStrategy strategy = PaymentFactory.getPaymentStrategy(paymentMethod);
        PaymentResult result = strategy.pay(totalAmount);
        if (!result.isSuccess()) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setMessage(result.getMessage());
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            orderRepository.save(order);
            inventoryService.releaseReservation(requestedItems);
            throw new RuntimeException("Payment failed: " + result.getMessage());
        }

        payment.setMessage(result.getMessage());
        if (paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
            payment.setStatus(PaymentStatus.PENDING);
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.CONFIRMED);
        }

        inventoryService.commitReservation(requestedItems);
        orderRepository.save(order);
        cart.clear();
        System.out.println("Order placed successfully!");
        return order;
    }

    public void cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order.getStatus() != OrderStatus.PLACED
                && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }

        Payment payment = order.getPayment();
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            PaymentStrategy strategy = PaymentFactory.getPaymentStrategy(payment.getMethod());
            boolean refunded = strategy.refund(payment.getAmount());
            if (!refunded) {
                throw new RuntimeException("Refund failed");
            }
            payment.setStatus(PaymentStatus.REFUNDED);
        }

        Map<String, Integer> itemsToRestock = new HashMap<>();
        for (OrderItem item : order.getItems()) {
            itemsToRestock.put(item.getProductId(), item.getQuantity());
        }
        inventoryService.restock(itemsToRestock);
        order.setStatus(OrderStatus.CANCELLED);
        System.out.println("Order cancelled successfully");
    }

    public void updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId);
        OrderStatus currentStatus = order.getStatus();
        boolean validTransition =
                (currentStatus == OrderStatus.PLACED && newStatus == OrderStatus.CONFIRMED)
                || (currentStatus == OrderStatus.CONFIRMED && newStatus == OrderStatus.SHIPPED)
                || (currentStatus == OrderStatus.SHIPPED && newStatus == OrderStatus.DELIVERED);

        if (!validTransition) {
            throw new RuntimeException("Invalid order status transition");
        }

        order.setStatus(newStatus);
        System.out.println("Order status updated to: " + newStatus);
    }

    public void collectCodPayment(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order.getPayment().getMethod() != PaymentMethod.CASH_ON_DELIVERY
                || order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("COD payment can only be collected on delivery");
        }

        order.getPayment().setStatus(PaymentStatus.SUCCESS);
        System.out.println("COD payment collected successfully");
    }

    public List<Order> getOrderHistory(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order trackOrder(String orderId) {
        return orderRepository.findById(orderId);
    }
}