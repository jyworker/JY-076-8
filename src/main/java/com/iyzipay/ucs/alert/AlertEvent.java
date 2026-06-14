package com.iyzipay.ucs.alert;

import java.util.Map;
import java.util.UUID;

public class AlertEvent {

    private String alertId;
    private AlertLevel level;
    private AlertType type;
    private String message;
    private String tenantId;
    private String resourceType;
    private String resourceId;
    private Long timestamp;
    private Map<String, Object> details;

    public AlertEvent() {
        this.alertId = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
    }

    public AlertEvent(AlertLevel level, AlertType type, String message) {
        this();
        this.level = level;
        this.type = type;
        this.message = message;
    }

    public String getAlertId() {
        return alertId;
    }

    public void setAlertId(String alertId) {
        this.alertId = alertId;
    }

    public AlertLevel getLevel() {
        return level;
    }

    public void setLevel(AlertLevel level) {
        this.level = level;
    }

    public AlertType getType() {
        return type;
    }

    public void setType(AlertType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }
}
