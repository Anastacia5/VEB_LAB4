package app.service;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class SessionRegistry implements HttpSessionListener {
    public static final String HISTORY_ATTRIBUTE = "pointHistory";
    private static final ConcurrentMap<String, HttpSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        sessions.put(event.getSession().getId(), event.getSession());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        sessions.remove(event.getSession().getId());
    }

    public void clearAllHistories() {
        sessions.values().forEach(session -> {
            try {
                session.removeAttribute(HISTORY_ATTRIBUTE);
            } catch (IllegalStateException ignored) {}
        });
    }
}
