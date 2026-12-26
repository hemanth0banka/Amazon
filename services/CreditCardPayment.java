package services;

import dtos.PaymentResult;
import java.math.BigDecimal;

public class CreditCardPayment implements PaymentStrategy {
    
    public PaymentResult pay(BigDecimal amount) {
        System.out.println("Processing Credit Card payment: " + amount);
        return new PaymentResult(true, "Card payment successful");
    }

    
    public boolean refund(BigDecimal amount) {
        System.out.println("Refunding to Credit Card: " + amount);
        return true;
    }
}