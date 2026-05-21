package services;

import java.util.concurrent.ExecutorService;

import notifications.NotificationChannel;

/**
 * Service because it represents a business communication workflow: notify riders/drivers of events.
 * ExecutorService is injected to keep thread policy outside this class. The application can choose fixed/cached/single
 * based on deployment needs, and tests can pass a direct/same-thread executor for deterministic assertions.
 */
public class NotificationService {
	private final NotificationChannel channel;
	private final ExecutorService notificationExecutor;
	
	public NotificationService(NotificationChannel channel, ExecutorService notificationExecutor) {
		this.channel = channel;
		this.notificationExecutor = notificationExecutor;
	}
	
	public void notifyAsync(String userId, String message) {
		notificationExecutor.submit(()->channel.send(userId, message));
	}
}
