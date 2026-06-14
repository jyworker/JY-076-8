package com.iyzipay.ucs.alert;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DefaultLoggingAlertListener implements AlertListener {

    private static final Logger logger = LoggerFactory.getLogger(DefaultLoggingAlertListener.class);
    private static final Gson gson = new Gson();

    @Override
    public void onAlert(AlertEvent event) {
        switch (event.getLevel()) {
            case CRITICAL:
                logger.error("CRITICAL ALERT: {}", gson.toJson(event));
                break;
            case ERROR:
                logger.error("ERROR ALERT: {}", gson.toJson(event));
                break;
            case WARNING:
                logger.warn("WARNING ALERT: {}", gson.toJson(event));
                break;
            case INFO:
            default:
                logger.info("INFO ALERT: {}", gson.toJson(event));
                break;
        }
    }
}
