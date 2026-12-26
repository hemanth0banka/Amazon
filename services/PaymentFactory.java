package services;

import enums.PaymentMethod;

public class PaymentFactory {
    public static PaymentStrategy getPaymentStrategy(PaymentMethod method) {
        switch (method) {
            case CREDIT_CARD:
                return new CreditCardPayment();
            case UPI:
                return new UpiPayment();
            case CASH_ON_DELIVERY:
                return new CashOnDeliveryPayment();
            default:
                throw new IllegalArgumentException("Unsupported payment method");
        }
    }
}