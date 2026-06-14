package com.iyzipay.ucs;

import com.google.gson.Gson;
import com.iyzipay.Request;
import com.iyzipay.model.ucs.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuditLogger {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogger.class);
    private static final Gson gson = new Gson();

    private AuditLogger() {
    }

    public static void log(String operation, String resourceType, String resourceId,
                           Request request, Object response, String tenantId, String operator) {
        AuditLog auditLog = new AuditLog();
        auditLog.setLogId(UUID.randomUUID().toString());
        auditLog.setTenantId(tenantId != null ? tenantId : TenantContext.getTenantId());
        auditLog.setOperator(operator != null ? operator : TenantContext.getOperator());
        auditLog.setOperation(operation);
        auditLog.setResourceType(resourceType);
        auditLog.setResourceId(resourceId);
        auditLog.setRequestBody(request != null ? gson.toJson(request) : null);
        auditLog.setResponseBody(response != null ? gson.toJson(response) : null);
        auditLog.setTimestamp(System.currentTimeMillis());

        Map<String, String> metadata = new HashMap<>();
        metadata.put("thread", Thread.currentThread().getName());
        auditLog.setMetadata(metadata);

        persist(auditLog);
    }

    public static void log(String operation, String resourceType, String resourceId,
                           Request request, Object response) {
        log(operation, resourceType, resourceId, request, response, null, null);
    }

    private static void persist(AuditLog auditLog) {
        logger.info("AUDIT_LOG: {}", gson.toJson(auditLog));
    }
}
