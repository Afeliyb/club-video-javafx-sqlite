package com.clubvideo.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de notifications — retards, quotas, alertes système.
 */
public class NotificationService {

    public enum Type { INFO, WARNING, DANGER }

    public static class Notification {
        public final String title;
        public final String message;
        public final Type   type;
        public final LocalDateTime time;
        public boolean read = false;

        public Notification(String title, String message, Type type) {
            this.title = title; this.message = message;
            this.type = type;  this.time = LocalDateTime.now();
        }
    }

    private static final List<Notification> notifications = new ArrayList<>();

    public static void add(String title, String message, Type type) {
        notifications.add(0, new Notification(title, message, type));
        if (notifications.size() > 20) notifications.remove(notifications.size()-1);
    }

    public static List<Notification> getAll()   { return notifications; }
    public static void clear()                   { notifications.clear(); }
    public static void markAllRead()             { notifications.forEach(n -> n.read = true); }

    public static long countUnread() {
        return notifications.stream().filter(n -> !n.read).count();
    }
}
