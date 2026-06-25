package refactoring;

public class PushNotificationService implements NotificationService {
    @Override
    public void notify(User user, String message) {
        System.out.println("Push notification to user " + user.getId() + ": " + message);
    }
}
