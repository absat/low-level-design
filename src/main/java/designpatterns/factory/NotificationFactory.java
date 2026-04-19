package designpatterns.factory;

import java.util.Locale;

public class NotificationFactory {
    public static Notification createNotification(String channel){
        if(channel == null || channel.isEmpty()){
            return null;
        }
        return switch(channel.toUpperCase()){
            case "SMS" -> new SMSNotification();
            case "EMAIL" -> new EmailNotification();
            default -> throw new IllegalArgumentException("Unknown channel " + channel);
        };
    }

    public static void main(String[] args){
        Notification notification = NotificationFactory.createNotification("SMS");
        notification.notifyUser();
    }
}
