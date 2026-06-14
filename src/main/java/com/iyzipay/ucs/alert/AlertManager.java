package com.iyzipay.ucs.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AlertManager {

    private static final Logger logger = LoggerFactory.getLogger(AlertManager.class);
    private static final AlertManager INSTANCE = new AlertManager();
    private static final List<AlertListener> LISTENERS = new ArrayList<>();
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    private AlertManager() {
    }

    public static AlertManager getInstance() {
        return INSTANCE;
    }

    public void registerListener(AlertListener listener) {
        LISTENERS.add(listener);
    }

    public void unregisterListener(AlertListener listener) {
        LISTENERS.remove(listener);
    }

    public void fireAlert(AlertEvent event) {
        logger.warn("ALERT FIRED: [{}] {} - {}", event.getLevel(), event.getType(), event.getMessage());
        for (AlertListener listener : LISTENERS) {
            EXECUTOR.submit(() -> {
                try {
                    listener.onAlert(event);
                } catch (Exception e) {
                    logger.error("Alert listener execution failed", e);
                }
            });
        }
    }

    public void fireAlert(AlertLevel level, AlertType type, String message) {
        AlertEvent event = new AlertEvent(level, type, message);
        fireAlert(event);
    }

    public void shutdown() {
        EXECUTOR.shutdown();
    }
}
