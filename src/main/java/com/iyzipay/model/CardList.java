package com.iyzipay.model;

import java.util.List;

import com.iyzipay.HttpClient;
import com.iyzipay.IyzipayResource;
import com.iyzipay.Options;
import com.iyzipay.request.RetrieveCardListRequest;
import com.iyzipay.ucs.AuditLogger;
import com.iyzipay.ucs.alert.AlertLevel;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.AlertType;

public class CardList extends IyzipayResource {

    private String cardUserKey;
    private List<Card> cardDetails;
    private String tenantId;
    private Integer totalCount;
    private Integer page;
    private Integer pageSize;

    public static CardList retrieve(RetrieveCardListRequest request, Options options) {
        String path = "/cardstorage/cards";
        preProcessRequest(request, options);
        CardList response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                CardList.class);
        postProcessResponse("RETRIEVE", "CardList", request.getCardUserKey(), request, response, options);
        return response;
    }

    public static CardList retrieveByPage(RetrieveCardListRequest request, Options options,
                                          int page, int pageSize) {
        String path = "/cardstorage/cards?page=" + page + "&pageSize=" + pageSize;
        preProcessRequest(request, options);
        CardList response = HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                CardList.class);
        response.setPage(page);
        response.setPageSize(pageSize);
        postProcessResponse("RETRIEVE_PAGED", "CardList", request.getCardUserKey(), request, response, options);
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
                    "Tenant ID is required for card list operation");
            throw new SecurityException("Tenant ID is required for card list operation");
        }
    }

    private static void postProcessResponse(String operation, String resourceType, String resourceId,
                                            com.iyzipay.Request request, Object response, Options options) {
        if (options.isAuditEnabled()) {
            AuditLogger.log(operation, resourceType, resourceId, request, response,
                    request.getTenantId(), request.getOperator());
        }
    }

    public String getCardUserKey() {
        return cardUserKey;
    }

    public void setCardUserKey(String cardUserKey) {
        this.cardUserKey = cardUserKey;
    }

    public List<Card> getCardDetails() {
        return cardDetails;
    }

    public void setCardDetails(List<Card> cardDetails) {
        this.cardDetails = cardDetails;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
