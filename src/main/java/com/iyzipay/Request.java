package com.iyzipay;

import com.iyzipay.ucs.TenantContext;

public class Request {

    private String locale;
    private String conversationId;
    private String tenantId;
    private Long version;
    private String operator;

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getTenantId() {
        if (tenantId != null) {
            return tenantId;
        }
        return TenantContext.getTenantId();
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getOperator() {
        if (operator != null) {
            return operator;
        }
        return TenantContext.getOperator();
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    @Override
    public String toString() {
        return new ToStringRequestBuilder(this)
                .append("locale", locale)
                .append("conversationId", conversationId)
                .append("tenantId", getTenantId())
                .append("version", version)
                .append("operator", getOperator())
                .toString();
    }
}
