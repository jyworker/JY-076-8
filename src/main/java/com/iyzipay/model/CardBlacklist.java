package com.iyzipay.model;

import com.iyzipay.HttpClient;
import com.iyzipay.IyzipayResource;
import com.iyzipay.Options;
import com.iyzipay.request.CardBlacklistRequest;
import com.iyzipay.request.RetrieveCardBlacklistRequest;
import com.iyzipay.request.ucs.BatchCardBlacklistRequest;
import com.iyzipay.model.ucs.BatchOperationResult;
import com.iyzipay.ucs.AuditLogger;
import com.iyzipay.ucs.VersionedEntity;
import com.iyzipay.ucs.alert.AlertLevel;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.AlertType;
import com.iyzipay.ucs.FieldEncryptionUtil;

public class CardBlacklist extends IyzipayResource implements VersionedEntity {

    private String cardNumber;
    private String encryptedCardNumber;
    private boolean blacklisted;
    private String tenantId;
    private Long version;
    private String cardToken;
    private String cardUserKey;
    private String reason;
    private Long createdAt;
    private Long expiresAt;

    public static IyzipayResource create(CardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/card";
        preProcessRequest(request, options);
        IyzipayResource response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                IyzipayResource.class);
        postProcessResponse("CREATE", "CardBlacklist", request.getCardToken(), request, response, options);
        return response;
    }

    public static IyzipayResource update(CardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/card/inactive";
        preProcessRequest(request, options);
        IyzipayResource response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                IyzipayResource.class);
        postProcessResponse("UPDATE", "CardBlacklist", request.getCardToken(), request, response, options);
        return response;
    }

    public static CardBlacklist retrieve(RetrieveCardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/card/retrieve";
        preProcessRequest(request, options);
        CardBlacklist response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                CardBlacklist.class);
        postProcessResponse("RETRIEVE", "CardBlacklist", null, request, response, options);
        return response;
    }

    public static IyzipayResource remove(CardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/card";
        preProcessRequest(request, options);
        IyzipayResource response = HttpClient.create().delete(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                IyzipayResource.class);
        postProcessResponse("DELETE", "CardBlacklist", request.getCardToken(), request, response, options);
        return response;
    }

    public static BatchOperationResult<CardBlacklist> batchCreate(BatchCardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/cards/batch";
        preProcessRequest(request, options);
        BatchOperationResult<CardBlacklist> response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                BatchOperationResult.class);

        if (!response.isAllSuccessful() && response.getFailureCount() > 0) {
            AlertManager.getInstance().fireAlert(AlertLevel.WARNING, AlertType.BATCH_OPERATION_FAILURE,
                    String.format("Batch blacklist creation failed: %d out of %d failed",
                            response.getFailureCount(), response.getTotalCount()));
        }

        postProcessResponse("BATCH_CREATE", "CardBlacklist", null, request, response, options);
        return response;
    }

    public static BatchOperationResult<CardBlacklist> batchRemove(BatchCardBlacklistRequest request, Options options) {
        String path = "/cardstorage/blacklist/cards/batch";
        preProcessRequest(request, options);
        BatchOperationResult<CardBlacklist> response = HttpClient.create().delete(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                BatchOperationResult.class);

        if (!response.isAllSuccessful() && response.getFailureCount() > 0) {
            AlertManager.getInstance().fireAlert(AlertLevel.WARNING, AlertType.BATCH_OPERATION_FAILURE,
                    String.format("Batch blacklist removal failed: %d out of %d failed",
                            response.getFailureCount(), response.getTotalCount()));
        }

        postProcessResponse("BATCH_DELETE", "CardBlacklist", null, request, response, options);
        return response;
    }

    private static void preProcessRequest(com.iyzipay.Request request, Options options) {
        if (request.getTenantId() == null && options.getTenantId() != null) {
            request.setTenantId(options.getTenantId());
        }
        validateTenant(request);
    }

    private static void validateTenant(com.iyzipay.Request request) {
        String tenantId = request.getTenantId();
        if (tenantId == null || tenantId.trim().isEmpty()) {
            AlertManager.getInstance().fireAlert(AlertLevel.CRITICAL, AlertType.TENANT_VIOLATION,
                    "Tenant ID is required for card blacklist operation");
            throw new SecurityException("Tenant ID is required for card blacklist operation");
        }
    }

    private static void postProcessResponse(String operation, String resourceType, String resourceId,
                                            com.iyzipay.Request request, Object response, Options options) {
        if (options.isAuditEnabled()) {
            AuditLogger.log(operation, resourceType, resourceId, request, response,
                    request.getTenantId(), request.getOperator());
        }
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getEncryptedCardNumber() {
        return encryptedCardNumber;
    }

    public void setEncryptedCardNumber(String encryptedCardNumber) {
        this.encryptedCardNumber = encryptedCardNumber;
    }

    public boolean isBlacklisted() {
        return blacklisted;
    }

    public void setBlacklisted(boolean blacklisted) {
        this.blacklisted = blacklisted;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    @Override
    public Long getVersion() {
        return version;
    }

    @Override
    public void setVersion(Long version) {
        this.version = version;
    }

    public String getCardToken() {
        return cardToken;
    }

    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
    }

    public String getCardUserKey() {
        return cardUserKey;
    }

    public void setCardUserKey(String cardUserKey) {
        this.cardUserKey = cardUserKey;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getMaskedCardNumber() {
        return FieldEncryptionUtil.maskCardNumber(cardNumber);
    }
}
