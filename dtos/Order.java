package dtos;

import enums.OrderStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String id;
    private String userId;
    private Address deliveryAddress;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Payment payment;
    private final long createdAt;

    public Order(String id, String userId, Address address,
                 List<OrderItem> items, BigDecimal totalAmount) {
        this.id = id;
        this.userId = userId;
        this.deliveryAddress = address;
        this.items = new ArrayList<>(items);
        this.totalAmount = totalAmount;
        this.status = OrderStatus.PLACED;
        this.createdAt = System.currentTimeMillis();
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Order ID: " + id
                + "\nStatus: " + status
                + "\nTotal: Rs. " + totalAmount
                + "\nDelivery Address: " + deliveryAddress;
    }
}