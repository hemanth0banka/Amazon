package services;

import dtos.PaymentResult;
import java.math.BigDecimal;

public class CashOnDeliveryPayment implements PaymentStrategy {

    public PaymentResult pay(BigDecimal amount) {
        System.out.println("Cash on Delivery selected");
        return new PaymentResult(true, "Payment will be collected on delivery");
    }

    public boolean refund(BigDecimal amount) {
        return true;
    }
}