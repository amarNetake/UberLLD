package payments;

import enums.PaymentMethodType;

/**
 * Stub external payment implementation.
 * In production, separate processors could exist for UPI, cards, and PayPal using Factory/Strategy.
 */
public class ExternalPaymentProcessorStub implements PaymentProcessor{

	@Override
	public boolean charge(String riderId, double amount, PaymentMethodType methodType) {
		System.out.println("Charged " + riderId + " amount " + amount + " using " + methodType);
        return true;
	}

}
