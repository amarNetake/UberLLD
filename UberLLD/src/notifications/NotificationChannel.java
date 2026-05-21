package notifications;

/**
 * NotificationChannel decouples domain workflows from delivery mechanism.
 * Console, SMS, push, and email implementations can be swapped without changing ride allocation.
 */
public interface NotificationChannel {
	public void send(String userId, String message);
}
