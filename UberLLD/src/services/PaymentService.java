package services;

import enums.PaymentMethodType;
import payments.PaymentProcessor;

/**
 * Service because charging is a business workflow around an external dependency.
 * Keeping it behind PaymentService lets TripLifecycleManager end trips without knowing payment provider details.
 */
public class PaymentService {
	private final PaymentProcessor paymentProcessor;

	public PaymentService(PaymentProcessor paymentProcessor) {
		this.paymentProcessor = paymentProcessor;
	}
	
	public boolean collectPayment(String riderId, double fare, PaymentMethodType methodType) {
		return paymentProcessor.charge(riderId, fare, methodType);
	}
}
