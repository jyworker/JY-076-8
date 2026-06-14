package com.iyzipay.model.ucs;

import com.iyzipay.IyzipayResource;

import java.util.List;

public class BatchOperationResult<T> extends IyzipayResource {

    private int totalCount;
    private int successCount;
    private int failureCount;
    private List<T> successItems;
    private List<BatchOperationError> errors;

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(int failureCount) {
        this.failureCount = failureCount;
    }

    public List<T> getSuccessItems() {
        return successItems;
    }

    public void setSuccessItems(List<T> successItems) {
        this.successItems = successItems;
    }

    public List<BatchOperationError> getErrors() {
        return errors;
    }

    public void setErrors(List<BatchOperationError> errors) {
        this.errors = errors;
    }

    public boolean isAllSuccessful() {
        return failureCount == 0;
    }
}
