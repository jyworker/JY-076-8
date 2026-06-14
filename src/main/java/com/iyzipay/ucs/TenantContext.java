package com.iyzipay.ucs;

public class TenantContext {

    private static final ThreadLocal<String> TENANT_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> OPERATOR_HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(String tenantId) {
        TENANT_ID_HOLDER.set(tenantId);
    }

    public static String getTenantId() {
        return TENANT_ID_HOLDER.get();
    }

    public static void setOperator(String operator) {
        OPERATOR_HOLDER.set(operator);
    }

    public static String getOperator() {
        return OPERATOR_HOLDER.get();
    }

    public static void clear() {
        TENANT_ID_HOLDER.remove();
        OPERATOR_HOLDER.remove();
    }
}
