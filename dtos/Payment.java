package dtos;

import enums.PaymentMethod;
import enums.PaymentStatus;
import java.math.BigDecimal;

public class Payment {
    private String id;
    private BigDecimal amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private String message;

    public Payment(String id, BigDecimal amount, PaymentMethod method) {
        this.id = id;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getId() {
        return id;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}