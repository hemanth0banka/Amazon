package services;

import dtos.PaymentResult;
import java.math.BigDecimal;

public class UpiPayment implements PaymentStrategy {

    public PaymentResult pay(BigDecimal amount) {
        System.out.println("Processing UPI payment: " + amount);
        return new PaymentResult(true, "UPI payment successful");
    }

    public boolean refund(BigDecimal amount) {
        System.out.println("Refunding through UPI: " + amount);
        return true;
    }
}