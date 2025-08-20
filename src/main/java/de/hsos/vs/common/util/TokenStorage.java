package de.hsos.vs.common.util;

import de.hsos.vs.common.model.UserData;

import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenStorage {
    private static final TokenStorage instance = new TokenStorage();

    private final ConcurrentHashMap<String, UserData> tokens = new ConcurrentHashMap<>();
    private final AtomicBoolean hasSessionClosed = new AtomicBoolean(false);
    private final ScheduledExecutorService scheduler;

    private TokenStorage() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            if (hasSessionClosed.getAndSet(false)) {
                System.out.println("Eine Session wurde geschlossen prüfe Tokens.");
                tokens.entrySet().removeIf(entry ->
                        isClosedSessionTimedOut(entry.getValue()));
            }
        }, 0, 10, TimeUnit.SECONDS);
    }

    private boolean isClosedSessionTimedOut(UserData data) {
        return data.isValid() &&
                data.getClosingTimestamp() - System.currentTimeMillis() > 10000;
    }

    public static TokenStorage getInstance() {
        return instance;
    }

    public void storeToken(String username, String token) {
        tokens.put(token, new UserData(username, token, true, 0));
    }

    public boolean isTokenValid(String token, String name) {
        return tokens.containsKey(token) && name.equals(tokens.get(token).getName());
    }

    public void markTokenAsClosed(String token) {
        UserData data = tokens.get(token);
        if (data != null) {
            data.setClosingTimestamp(System.currentTimeMillis());
            data.setValid(false);
            hasSessionClosed.set(true);
        }
    }

    public UserData getUserData(String token) {
        return tokens.get(token);
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdown();
            }
        } catch (InterruptedException e) {
            scheduler.shutdown();
            Thread.currentThread().interrupt();
        }
    }
}
