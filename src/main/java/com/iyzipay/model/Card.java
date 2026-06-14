package com.iyzipay.model;

import com.iyzipay.HttpClient;
import com.iyzipay.IyzipayResource;
import com.iyzipay.Options;
import com.iyzipay.request.CreateCardRequest;
import com.iyzipay.request.DeleteCardRequest;
import com.iyzipay.request.ucs.BatchCreateCardRequest;
import com.iyzipay.request.ucs.BatchDeleteCardRequest;
import com.iyzipay.model.ucs.BatchOperationError;
import com.iyzipay.model.ucs.BatchOperationResult;
import com.iyzipay.ucs.AuditLogger;
import com.iyzipay.ucs.OptimisticLockException;
import com.iyzipay.ucs.VersionedEntity;
import com.iyzipay.ucs.alert.AlertLevel;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.AlertType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Card extends IyzipayResource implements VersionedEntity {

    private String externalId;
    private String email;
    private String cardUserKey;
    private String cardToken;
    private String cardAlias;
    private String binNumber;
    private String lastFourDigits;
    private String cardType;
    private String cardAssociation;
    private String cardFamily;
    private Long cardBankCode;
    private String cardBankName;
    private String cardHolderName;
    private String expireMonth;
    private String expireYear;
    private Map<String, String> metadata;
    private String tenantId;
    private Long version;
    private Boolean encrypted;

    public static Card create(CreateCardRequest request, Options options) {
        String path = "/cardstorage/card";
        preProcessRequest(request, options);
        Card response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Card.class);
        postProcessResponse("CREATE", "Card", response.getCardToken(), request, response, options);
        return response;
    }

    public static Card delete(DeleteCardRequest request, Options options) {
        String path = "/cardstorage/card";
        preProcessRequest(request, options);
        Card response = HttpClient.create().delete(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Card.class);
        postProcessResponse("DELETE", "Card", request.getCardToken(), request, response, options);
        return response;
    }

    public static Card update(CreateCardRequest request, Options options) {
        String path = "/cardstorage/card";
        preProcessRequest(request, options);
        checkVersion(request, "Card", request.getCardUserKey());
        Card response = HttpClient.create().put(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Card.class);
        postProcessResponse("UPDATE", "Card", response.getCardToken(), request, response, options);
        return response;
    }

    public static BatchOperationResult<Card> batchCreate(BatchCreateCardRequest request, Options options) {
        String path = "/cardstorage/cards/batch";
        preProcessRequest(request, options);

        if (request.getCards() != null && options.isEncryptionEnabled()) {
            String encryptionKey = options.getEncryptionKey() != null ?
                    options.getEncryptionKey() : "iyzipay-ucs-key-2024";
            for (CardInformation card : request.getCards()) {
                card.encryptSensitiveFields(encryptionKey);
            }
        }

        BatchOperationResult<Card> response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                BatchOperationResult.class);

        if (!response.isAllSuccessful() && response.getFailureCount() > 0) {
            AlertManager.getInstance().fireAlert(AlertLevel.WARNING, AlertType.BATCH_OPERATION_FAILURE,
                    String.format("Batch card creation failed: %d out of %d failed",
                            response.getFailureCount(), response.getTotalCount()));
        }

        postProcessResponse("BATCH_CREATE", "Card", null, request, response, options);
        return response;
    }

    public static BatchOperationResult<Card> batchDelete(BatchDeleteCardRequest request, Options options) {
        String path = "/cardstorage/cards/batch";
        preProcessRequest(request, options);
        BatchOperationResult<Card> response = HttpClient.create().delete(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                BatchOperationResult.class);

        if (!response.isAllSuccessful() && response.getFailureCount() > 0) {
            AlertManager.getInstance().fireAlert(AlertLevel.WARNING, AlertType.BATCH_OPERATION_FAILURE,
                    String.format("Batch card deletion failed: %d out of %d failed",
                            response.getFailureCount(), response.getTotalCount()));
        }

        postProcessResponse("BATCH_DELETE", "Card", null, request, response, options);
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
                    "Tenant ID is required for card operation");
            throw new SecurityException("Tenant ID is required for card operation");
        }
    }

    private static void checkVersion(com.iyzipay.Request request, String entityType, String entityId) {
        if (request.getVersion() != null) {
            if (request.getVersion() < 0) {
                throw new OptimisticLockException(entityType, entityId, request.getVersion(), null);
            }
        }
    }

    private static void postProcessResponse(String operation, String resourceType, String resourceId,
                                            com.iyzipay.Request request, Object response, Options options) {
        if (options.isAuditEnabled()) {
            AuditLogger.log(operation, resourceType, resourceId, request, response,
                    request.getTenantId(), request.getOperator());
        }
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCardUserKey() {
        return cardUserKey;
    }

    public void setCardUserKey(String cardUserKey) {
        this.cardUserKey = cardUserKey;
    }

    public String getCardToken() {
        return cardToken;
    }

    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
    }

    public String getCardAlias() {
        return cardAlias;
    }

    public void setCardAlias(String cardAlias) {
        this.cardAlias = cardAlias;
    }

    public String getBinNumber() {
        return binNumber;
    }

    public void setBinNumber(String binNumber) {
        this.binNumber = binNumber;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    public void setLastFourDigits(String lastFourDigits) {
        this.lastFourDigits = lastFourDigits;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardAssociation() {
        return cardAssociation;
    }

    public void setCardAssociation(String cardAssociation) {
        this.cardAssociation = cardAssociation;
    }

    public String getCardFamily() {
        return cardFamily;
    }

    public void setCardFamily(String cardFamily) {
        this.cardFamily = cardFamily;
    }

    public Long getCardBankCode() {
        return cardBankCode;
    }

    public void setCardBankCode(Long cardBankCode) {
        this.cardBankCode = cardBankCode;
    }

    public String getCardBankName() {
        return cardBankName;
    }

    public void setCardBankName(String cardBankName) {
        this.cardBankName = cardBankName;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public String getExpireMonth() {
        return expireMonth;
    }

    public void setExpireMonth(String expireMonth) {
        this.expireMonth = expireMonth;
    }

    public String getExpireYear() {
        return expireYear;
    }

    public void setExpireYear(String expireYear) {
        this.expireYear = expireYear;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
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

    public Boolean getEncrypted() {
        return encrypted;
    }

    public void setEncrypted(Boolean encrypted) {
        this.encrypted = encrypted;
    }
}
