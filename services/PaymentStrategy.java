package services;

import dtos.PaymentResult;
import java.math.BigDecimal;

public interface PaymentStrategy {
    PaymentResult pay(BigDecimal amount);

    boolean refund(BigDecimal amount);
}