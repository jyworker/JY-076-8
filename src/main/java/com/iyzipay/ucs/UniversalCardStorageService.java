package com.iyzipay.ucs;

import com.iyzipay.Options;
import com.iyzipay.model.Card;
import com.iyzipay.model.CardBlacklist;
import com.iyzipay.model.CardInformation;
import com.iyzipay.model.CardList;
import com.iyzipay.model.ucs.BatchOperationResult;
import com.iyzipay.request.CardBlacklistRequest;
import com.iyzipay.request.CreateCardRequest;
import com.iyzipay.request.DeleteCardRequest;
import com.iyzipay.request.RetrieveCardBlacklistRequest;
import com.iyzipay.request.RetrieveCardListRequest;
import com.iyzipay.request.ucs.BatchCardBlacklistRequest;
import com.iyzipay.request.ucs.BatchCreateCardRequest;
import com.iyzipay.request.ucs.BatchDeleteCardRequest;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.DefaultLoggingAlertListener;

import java.util.List;

public class UniversalCardStorageService {

    private final Options options;

    static {
        AlertManager.getInstance().registerListener(new DefaultLoggingAlertListener());
    }

    public UniversalCardStorageService(Options options) {
        this.options = options;
    }

    public Card createCard(CreateCardRequest request) {
        if (options.isEncryptionEnabled() && request.getCard() != null) {
            String encryptionKey = options.getEncryptionKey() != null ?
                    options.getEncryptionKey() : "iyzipay-ucs-key-2024";
            request.getCard().encryptSensitiveFields(encryptionKey);
        }
        return Card.create(request, options);
    }

    public Card updateCard(CreateCardRequest request) {
        if (options.isEncryptionEnabled() && request.getCard() != null) {
            String encryptionKey = options.getEncryptionKey() != null ?
                    options.getEncryptionKey() : "iyzipay-ucs-key-2024";
            request.getCard().encryptSensitiveFields(encryptionKey);
        }
        return Card.update(request, options);
    }

    public Card deleteCard(DeleteCardRequest request) {
        return Card.delete(request, options);
    }

    public CardList retrieveCardList(RetrieveCardListRequest request) {
        return CardList.retrieve(request, options);
    }

    public CardList retrieveCardListPaged(RetrieveCardListRequest request, int page, int pageSize) {
        return CardList.retrieveByPage(request, options, page, pageSize);
    }

    public BatchOperationResult<Card> batchCreateCards(BatchCreateCardRequest request) {
        return Card.batchCreate(request, options);
    }

    public BatchOperationResult<Card> batchDeleteCards(BatchDeleteCardRequest request) {
        return Card.batchDelete(request, options);
    }

    public com.iyzipay.IyzipayResource addToBlacklist(CardBlacklistRequest request) {
        return CardBlacklist.create(request, options);
    }

    public com.iyzipay.IyzipayResource updateBlacklist(CardBlacklistRequest request) {
        return CardBlacklist.update(request, options);
    }

    public com.iyzipay.IyzipayResource removeFromBlacklist(CardBlacklistRequest request) {
        return CardBlacklist.remove(request, options);
    }

    public CardBlacklist retrieveBlacklist(RetrieveCardBlacklistRequest request) {
        return CardBlacklist.retrieve(request, options);
    }

    public BatchOperationResult<CardBlacklist> batchAddToBlacklist(BatchCardBlacklistRequest request) {
        return CardBlacklist.batchCreate(request, options);
    }

    public BatchOperationResult<CardBlacklist> batchRemoveFromBlacklist(BatchCardBlacklistRequest request) {
        return CardBlacklist.batchRemove(request, options);
    }

    public void setCurrentTenant(String tenantId, String operator) {
        TenantContext.setTenantId(tenantId);
        TenantContext.setOperator(operator);
    }

    public void clearCurrentTenant() {
        TenantContext.clear();
    }

    public String encryptCardNumber(String cardNumber) {
        String encryptionKey = options.getEncryptionKey() != null ?
                options.getEncryptionKey() : "iyzipay-ucs-key-2024";
        return FieldEncryptionUtil.encrypt(cardNumber, encryptionKey);
    }

    public String decryptCardNumber(String encryptedCardNumber) {
        String encryptionKey = options.getEncryptionKey() != null ?
                options.getEncryptionKey() : "iyzipay-ucs-key-2024";
        return FieldEncryptionUtil.decrypt(encryptedCardNumber, encryptionKey);
    }

    public String maskCardNumber(String cardNumber) {
        return FieldEncryptionUtil.maskCardNumber(cardNumber);
    }

    public void encryptCardInformation(CardInformation cardInformation) {
        String encryptionKey = options.getEncryptionKey() != null ?
                options.getEncryptionKey() : "iyzipay-ucs-key-2024";
        cardInformation.encryptSensitiveFields(encryptionKey);
    }

    public void decryptCardInformation(CardInformation cardInformation) {
        String encryptionKey = options.getEncryptionKey() != null ?
                options.getEncryptionKey() : "iyzipay-ucs-key-2024";
        cardInformation.decryptSensitiveFields(encryptionKey);
    }

    public Options getOptions() {
        return options;
    }
}
