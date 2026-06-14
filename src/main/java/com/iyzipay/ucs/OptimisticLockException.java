package com.iyzipay.ucs;

public class OptimisticLockException extends RuntimeException {

    private final String entityType;
    private final String entityId;
    private final Long expectedVersion;
    private final Long actualVersion;

    public OptimisticLockException(String entityType, String entityId,
                                   Long expectedVersion, Long actualVersion) {
        super(String.format("Optimistic lock conflict for %s %s: expected version %d, actual version %d",
                entityType, entityId, expectedVersion, actualVersion));
        this.entityType = entityType;
        this.entityId = entityId;
        this.expectedVersion = expectedVersion;
        this.actualVersion = actualVersion;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public Long getExpectedVersion() {
        return expectedVersion;
    }

    public Long getActualVersion() {
        return actualVersion;
    }
}
