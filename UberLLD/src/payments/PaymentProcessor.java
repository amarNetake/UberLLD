package payments;

import enums.PaymentMethodType;

/**
 * PaymentProcessor is an extension point for external payments.
 * Payments are assumed external, so the ride domain depends only on success/failure, not provider SDK details.
 */
public interface PaymentProcessor {
	boolean charge(String riderId, double amount, PaymentMethodType methodType);
}
