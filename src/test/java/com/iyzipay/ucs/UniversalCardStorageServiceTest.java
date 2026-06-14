package com.iyzipay.ucs;

import com.iyzipay.Options;
import com.iyzipay.model.Card;
import com.iyzipay.model.CardBlacklist;
import com.iyzipay.model.CardInformation;
import com.iyzipay.model.CardList;
import com.iyzipay.model.ucs.BatchOperationError;
import com.iyzipay.model.ucs.BatchOperationResult;
import com.iyzipay.request.CardBlacklistRequest;
import com.iyzipay.request.CreateCardRequest;
import com.iyzipay.request.DeleteCardRequest;
import com.iyzipay.request.RetrieveCardBlacklistRequest;
import com.iyzipay.request.RetrieveCardListRequest;
import com.iyzipay.request.ucs.BatchCardBlacklistRequest;
import com.iyzipay.request.ucs.BatchCreateCardRequest;
import com.iyzipay.request.ucs.BatchDeleteCardRequest;
import com.iyzipay.ucs.alert.AlertEvent;
import com.iyzipay.ucs.alert.AlertListener;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.AlertLevel;
import com.iyzipay.ucs.alert.AlertType;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class UniversalCardStorageServiceTest {

    private Options options;
    private UniversalCardStorageService service;
    private TestAlertListener testAlertListener;

    @Before
    public void setUp() {
        options = new Options();
        options.setApiKey("test-api-key");
        options.setSecretKey("test-secret-key");
        options.setBaseUrl("https://sandbox-api.iyzipay.com");
        options.setTenantId("tenant-001");
        options.setEncryptionKey("test-encryption-key-2024");
        options.setAuditEnabled(true);
        options.setEncryptionEnabled(true);

        service = new UniversalCardStorageService(options);

        testAlertListener = new TestAlertListener();
        AlertManager.getInstance().registerListener(testAlertListener);
    }

    @After
    public void tearDown() {
        AlertManager.getInstance().unregisterListener(testAlertListener);
        TenantContext.clear();
    }

    @Test
    public void testTenantContext() {
        assertNull(TenantContext.getTenantId());
        assertNull(TenantContext.getOperator());

        TenantContext.setTenantId("tenant-123");
        TenantContext.setOperator("user-456");

        assertEquals("tenant-123", TenantContext.getTenantId());
        assertEquals("user-456", TenantContext.getOperator());

        service.setCurrentTenant("tenant-789", "user-012");
        assertEquals("tenant-789", TenantContext.getTenantId());
        assertEquals("user-012", TenantContext.getOperator());

        service.clearCurrentTenant();
        assertNull(TenantContext.getTenantId());
        assertNull(TenantContext.getOperator());
    }

    @Test
    public void testFieldEncryption() {
        String cardNumber = "5528790000000008";
        String cardHolderName = "JOHN DOE";

        String encryptedNumber = service.encryptCardNumber(cardNumber);
        assertNotNull(encryptedNumber);
        assertNotEquals(cardNumber, encryptedNumber);

        String decryptedNumber = service.decryptCardNumber(encryptedNumber);
        assertEquals(cardNumber, decryptedNumber);

        String maskedNumber = service.maskCardNumber(cardNumber);
        assertEquals("552879********0008", maskedNumber);

        CardInformation cardInfo = new CardInformation();
        cardInfo.setCardNumber(cardNumber);
        cardInfo.setCardHolderName(cardHolderName);
        cardInfo.setCardAlias("my-card");
        cardInfo.setExpireMonth("12");
        cardInfo.setExpireYear("2028");

        service.encryptCardInformation(cardInfo);
        assertTrue(cardInfo.isEncrypted());
        assertNotNull(cardInfo.getEncryptedCardNumber());
        assertNotNull(cardInfo.getEncryptedCardHolderName());
        assertNotEquals(cardNumber, cardInfo.getEncryptedCardNumber());
        assertNotEquals(cardHolderName, cardInfo.getEncryptedCardHolderName());

        service.decryptCardInformation(cardInfo);
        assertEquals(cardNumber, cardInfo.getCardNumber());
        assertEquals(cardHolderName, cardInfo.getCardHolderName());
    }

    @Test
    public void testFieldEncryptionUtilDirect() {
        String plainText = "sensitive-data-123";
        String key = "test-key-2024";

        String encrypted = FieldEncryptionUtil.encrypt(plainText, key);
        assertNotNull(encrypted);
        assertNotEquals(plainText, encrypted);

        String decrypted = FieldEncryptionUtil.decrypt(encrypted, key);
        assertEquals(plainText, decrypted);

        String masked = FieldEncryptionUtil.maskCardNumber("5528790000000008");
        assertEquals("552879********0008", masked);

        masked = FieldEncryptionUtil.maskCardNumber("1234");
        assertEquals("1234", masked);
    }

    @Test
    public void testVersionedEntity() {
        Card card = new Card();
        card.setVersion(1L);
        assertEquals(Long.valueOf(1L), card.getVersion());

        card.setVersion(2L);
        assertEquals(Long.valueOf(2L), card.getVersion());

        CardBlacklist blacklist = new CardBlacklist();
        blacklist.setVersion(5L);
        assertEquals(Long.valueOf(5L), blacklist.getVersion());
    }

    @Test
    public void testOptimisticLockException() {
        OptimisticLockException ex = new OptimisticLockException("Card", "card-123", 1L, 2L);
        assertEquals("Card", ex.getEntityType());
        assertEquals("card-123", ex.getEntityId());
        assertEquals(Long.valueOf(1L), ex.getExpectedVersion());
        assertEquals(Long.valueOf(2L), ex.getActualVersion());
        assertTrue(ex.getMessage().contains("Card"));
        assertTrue(ex.getMessage().contains("card-123"));
    }

    @Test
    public void testAlertSystem() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        testAlertListener.setLatch(latch);

        AlertManager.getInstance().fireAlert(AlertLevel.WARNING, AlertType.ENCRYPTION_ERROR, "Test alert");

        latch.await();

        List<AlertEvent> events = testAlertListener.getEvents();
        assertFalse(events.isEmpty());
        AlertEvent event = events.get(events.size() - 1);
        assertEquals(AlertLevel.WARNING, event.getLevel());
        assertEquals(AlertType.ENCRYPTION_ERROR, event.getType());
        assertEquals("Test alert", event.getMessage());
        assertNotNull(event.getAlertId());
        assertNotNull(event.getTimestamp());
    }

    @Test
    public void testAlertEvent() {
        AlertEvent event = new AlertEvent();
        event.setLevel(AlertLevel.CRITICAL);
        event.setType(AlertType.CONCURRENCY_CONFLICT);
        event.setMessage("Concurrent update detected");
        event.setTenantId("tenant-001");
        event.setResourceType("Card");
        event.setResourceId("card-123");

        assertNotNull(event.getAlertId());
        assertNotNull(event.getTimestamp());
        assertEquals(AlertLevel.CRITICAL, event.getLevel());
        assertEquals(AlertType.CONCURRENCY_CONFLICT, event.getType());
        assertEquals("tenant-001", event.getTenantId());
    }

    @Test
    public void testOptionsExtension() {
        Options opts = new Options();
        opts.setApiKey("key");
        opts.setSecretKey("secret");
        opts.setBaseUrl("url");
        opts.setTenantId("tenant-100");
        opts.setEncryptionKey("enc-key");
        opts.setAuditEnabled(false);
        opts.setEncryptionEnabled(false);

        assertEquals("tenant-100", opts.getTenantId());
        assertEquals("enc-key", opts.getEncryptionKey());
        assertFalse(opts.isAuditEnabled());
        assertFalse(opts.isEncryptionEnabled());
    }

    @Test
    public void testRequestExtension() {
        CreateCardRequest request = new CreateCardRequest();
        request.setLocale("en");
        request.setConversationId("conv-123");
        request.setTenantId("tenant-200");
        request.setVersion(3L);
        request.setOperator("user-admin");

        assertEquals("tenant-200", request.getTenantId());
        assertEquals(Long.valueOf(3L), request.getVersion());
        assertEquals("user-admin", request.getOperator());

        TenantContext.setTenantId("context-tenant");
        TenantContext.setOperator("context-user");

        CreateCardRequest request2 = new CreateCardRequest();
        assertEquals("context-tenant", request2.getTenantId());
        assertEquals("context-user", request2.getOperator());
    }

    @Test
    public void testCardInformationToStringMasksCardNumber() {
        CardInformation cardInfo = new CardInformation();
        cardInfo.setCardNumber("5528790000000008");
        cardInfo.setCardHolderName("JOHN DOE");
        cardInfo.setCardAlias("my-card");

        String toString = cardInfo.toString();
        assertTrue(toString.contains("552879********0008"));
        assertFalse(toString.contains("5528790000000008"));
    }

    @Test
    public void testBatchOperationResult() {
        BatchOperationResult<Card> result = new BatchOperationResult<>();
        result.setTotalCount(10);
        result.setSuccessCount(8);
        result.setFailureCount(2);

        List<Card> successItems = new ArrayList<>();
        Card card1 = new Card();
        card1.setCardToken("token-1");
        successItems.add(card1);
        result.setSuccessItems(successItems);

        List<BatchOperationError> errors = new ArrayList<>();
        BatchOperationError error = new BatchOperationError();
        error.setIndex(0);
        error.setItemId("item-1");
        error.setErrorCode("ERROR_001");
        error.setErrorMessage("Failed to create card");
        errors.add(error);
        result.setErrors(errors);

        assertEquals(10, result.getTotalCount());
        assertEquals(8, result.getSuccessCount());
        assertEquals(2, result.getFailureCount());
        assertFalse(result.isAllSuccessful());
        assertEquals(1, result.getSuccessItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals("ERROR_001", result.getErrors().get(0).getErrorCode());

        result.setFailureCount(0);
        assertTrue(result.isAllSuccessful());
    }

    @Test
    public void testBatchOperationError() {
        BatchOperationError error = new BatchOperationError();
        error.setIndex(5);
        error.setItemId("card-123");
        error.setErrorCode("VALIDATION_ERROR");
        error.setErrorMessage("Invalid card number");
        error.setErrorGroup("CARD_VALIDATION");

        assertEquals(5, error.getIndex());
        assertEquals("card-123", error.getItemId());
        assertEquals("VALIDATION_ERROR", error.getErrorCode());
        assertEquals("Invalid card number", error.getErrorMessage());
        assertEquals("CARD_VALIDATION", error.getErrorGroup());
    }

    @Test
    public void testBatchRequests() {
        BatchCreateCardRequest createRequest = new BatchCreateCardRequest();
        createRequest.setExternalId("ext-123");
        createRequest.setEmail("test@example.com");
        createRequest.setCardUserKey("user-key-123");
        createRequest.setTenantId("tenant-001");

        List<CardInformation> cards = new ArrayList<>();
        CardInformation card1 = new CardInformation();
        card1.setCardNumber("5528790000000008");
        cards.add(card1);
        createRequest.setCards(cards);

        assertEquals("ext-123", createRequest.getExternalId());
        assertEquals("test@example.com", createRequest.getEmail());
        assertEquals("user-key-123", createRequest.getCardUserKey());
        assertEquals(1, createRequest.getCards().size());
        assertEquals("tenant-001", createRequest.getTenantId());

        BatchDeleteCardRequest deleteRequest = new BatchDeleteCardRequest();
        deleteRequest.setCardUserKey("user-key-123");
        deleteRequest.setCardTokens(Arrays.asList("token-1", "token-2", "token-3"));
        deleteRequest.setTenantId("tenant-001");

        assertEquals("user-key-123", deleteRequest.getCardUserKey());
        assertEquals(3, deleteRequest.getCardTokens().size());
        assertEquals("tenant-001", deleteRequest.getTenantId());

        BatchCardBlacklistRequest blacklistRequest = new BatchCardBlacklistRequest();
        blacklistRequest.setCardTokens(Arrays.asList("token-1", "token-2"));
        blacklistRequest.setCardUserKey("user-key-123");
        blacklistRequest.setTenantId("tenant-001");

        assertEquals(2, blacklistRequest.getCardTokens().size());
        assertEquals("user-key-123", blacklistRequest.getCardUserKey());
        assertEquals("tenant-001", blacklistRequest.getTenantId());
    }

    @Test
    public void testCardBlacklistExtensions() {
        CardBlacklist blacklist = new CardBlacklist();
        blacklist.setCardNumber("5528790000000008");
        blacklist.setBlacklisted(true);
        blacklist.setTenantId("tenant-001");
        blacklist.setVersion(1L);
        blacklist.setCardToken("token-123");
        blacklist.setCardUserKey("user-key-123");
        blacklist.setReason("Fraud detected");
        blacklist.setCreatedAt(System.currentTimeMillis());
        blacklist.setExpiresAt(System.currentTimeMillis() + 86400000);

        assertEquals("tenant-001", blacklist.getTenantId());
        assertEquals(Long.valueOf(1L), blacklist.getVersion());
        assertEquals("token-123", blacklist.getCardToken());
        assertEquals("Fraud detected", blacklist.getReason());
        assertNotNull(blacklist.getCreatedAt());
        assertNotNull(blacklist.getExpiresAt());
        assertEquals("552879********0008", blacklist.getMaskedCardNumber());
    }

    @Test
    public void testCardExtensions() {
        Card card = new Card();
        card.setExternalId("ext-123");
        card.setEmail("test@example.com");
        card.setCardUserKey("user-key-123");
        card.setCardToken("token-123");
        card.setTenantId("tenant-001");
        card.setVersion(2L);
        card.setEncrypted(true);

        assertEquals("tenant-001", card.getTenantId());
        assertEquals(Long.valueOf(2L), card.getVersion());
        assertTrue(card.getEncrypted());
    }

    @Test
    public void testCardListExtensions() {
        CardList cardList = new CardList();
        cardList.setCardUserKey("user-key-123");
        cardList.setTenantId("tenant-001");
        cardList.setTotalCount(100);
        cardList.setPage(1);
        cardList.setPageSize(20);

        assertEquals("tenant-001", cardList.getTenantId());
        assertEquals(Integer.valueOf(100), cardList.getTotalCount());
        assertEquals(Integer.valueOf(1), cardList.getPage());
        assertEquals(Integer.valueOf(20), cardList.getPageSize());
    }

    @Test
    public void testAuditLogger() {
        CreateCardRequest request = new CreateCardRequest();
        request.setConversationId("conv-123");
        request.setTenantId("tenant-001");
        request.setOperator("user-123");

        Card response = new Card();
        response.setStatus("success");
        response.setCardToken("token-123");

        AuditLogger.log("CREATE", "Card", "token-123", request, response);
        AuditLogger.log("CREATE", "Card", "token-123", request, response, "tenant-002", "user-456");
    }

    @Test
    public void testConcurrentTenantContext() throws InterruptedException {
        int threadCount = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            new Thread(() -> {
                try {
                    String expectedTenant = "tenant-" + threadIndex;
                    String expectedOperator = "operator-" + threadIndex;

                    TenantContext.setTenantId(expectedTenant);
                    TenantContext.setOperator(expectedOperator);

                    Thread.sleep(10);

                    assertEquals(expectedTenant, TenantContext.getTenantId());
                    assertEquals(expectedOperator, TenantContext.getOperator());

                    successCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    TenantContext.clear();
                    latch.countDown();
                }
            }).start();
        }

        latch.await();
        assertEquals(threadCount, successCount.get());
    }

    @Test
    public void testAlertLevelEnum() {
        assertEquals(AlertLevel.INFO, AlertLevel.valueOf("INFO"));
        assertEquals(AlertLevel.WARNING, AlertLevel.valueOf("WARNING"));
        assertEquals(AlertLevel.ERROR, AlertLevel.valueOf("ERROR"));
        assertEquals(AlertLevel.CRITICAL, AlertLevel.valueOf("CRITICAL"));
    }

    @Test
    public void testAlertTypeEnum() {
        assertEquals(AlertType.CONCURRENCY_CONFLICT, AlertType.valueOf("CONCURRENCY_CONFLICT"));
        assertEquals(AlertType.ENCRYPTION_ERROR, AlertType.valueOf("ENCRYPTION_ERROR"));
        assertEquals(AlertType.BATCH_OPERATION_FAILURE, AlertType.valueOf("BATCH_OPERATION_FAILURE"));
        assertEquals(AlertType.TENANT_VIOLATION, AlertType.valueOf("TENANT_VIOLATION"));
        assertEquals(AlertType.AUDIT_LOG_FAILURE, AlertType.valueOf("AUDIT_LOG_FAILURE"));
        assertEquals(AlertType.RATE_LIMIT_EXCEEDED, AlertType.valueOf("RATE_LIMIT_EXCEEDED"));
        assertEquals(AlertType.DATA_INTEGRITY_ERROR, AlertType.valueOf("DATA_INTEGRITY_ERROR"));
    }

    @Test
    public void testUniversalCardStorageServiceGetOptions() {
        assertSame(options, service.getOptions());
    }

    @Test(expected = SecurityException.class)
    public void testTenantValidationWithoutTenantId() {
        Options noTenantOptions = new Options();
        noTenantOptions.setApiKey("test-key");
        noTenantOptions.setSecretKey("test-secret");
        noTenantOptions.setBaseUrl("https://test.com");
        noTenantOptions.setTenantId(null);

        UniversalCardStorageService noTenantService = new UniversalCardStorageService(noTenantOptions);

        CreateCardRequest request = new CreateCardRequest();
        request.setTenantId(null);

        DeleteCardRequest deleteRequest = new DeleteCardRequest();
        deleteRequest.setCardToken("token-123");
        deleteRequest.setCardUserKey("user-key-123");

        Card.delete(deleteRequest, noTenantOptions);
    }

    @Test
    public void testTenantValidationWithTenantIdInContext() {
        Options noTenantOptions = new Options();
        noTenantOptions.setApiKey("test-key");
        noTenantOptions.setSecretKey("test-secret");
        noTenantOptions.setBaseUrl("https://test.com");
        noTenantOptions.setTenantId(null);

        TenantContext.setTenantId("context-tenant");

        RetrieveCardListRequest request = new RetrieveCardListRequest();
        request.setCardUserKey("user-key-123");

        assertNotNull(request.getTenantId());
        assertEquals("context-tenant", request.getTenantId());
    }

    private static class TestAlertListener implements AlertListener {
        private final List<AlertEvent> events = new ArrayList<>();
        private CountDownLatch latch;

        @Override
        public void onAlert(AlertEvent event) {
            events.add(event);
            if (latch != null) {
                latch.countDown();
            }
        }

        public List<AlertEvent> getEvents() {
            return events;
        }

        public void setLatch(CountDownLatch latch) {
            this.latch = latch;
        }
    }
}
