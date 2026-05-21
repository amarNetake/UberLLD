package notifications;

/**
 * Demo channel that prints notifications.
 * It is intentionally dumb; retry, templates, and provider failover would belong behind this same interface.
 */
public class ConsoleNotificationChannel implements NotificationChannel {

	@Override
	public void send(String userId, String message) {
		System.out.println("Notification to [%s]: %s".formatted(userId, message));
	}

}
