package com.iyzipay.model;

import com.iyzipay.ToStringRequestBuilder;
import com.iyzipay.ucs.FieldEncryptionUtil;
import com.iyzipay.ucs.alert.AlertLevel;
import com.iyzipay.ucs.alert.AlertManager;
import com.iyzipay.ucs.alert.AlertType;

import java.util.Map;

public class CardInformation {

    private String cardAlias;
    private String cardNumber;
    private String expireYear;
    private String expireMonth;
    private String cardHolderName;
    private Map<String, String> metadata;
    private String encryptedCardNumber;
    private String encryptedCardHolderName;
    private boolean encrypted;

    public String getCardAlias() {
        return cardAlias;
    }

    public void setCardAlias(String cardAlias) {
        this.cardAlias = cardAlias;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getExpireYear() {
        return expireYear;
    }

    public void setExpireYear(String expireYear) {
        this.expireYear = expireYear;
    }

    public String getExpireMonth() {
        return expireMonth;
    }

    public void setExpireMonth(String expireMonth) {
        this.expireMonth = expireMonth;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public String getEncryptedCardNumber() {
        return encryptedCardNumber;
    }

    public void setEncryptedCardNumber(String encryptedCardNumber) {
        this.encryptedCardNumber = encryptedCardNumber;
    }

    public String getEncryptedCardHolderName() {
        return encryptedCardHolderName;
    }

    public void setEncryptedCardHolderName(String encryptedCardHolderName) {
        this.encryptedCardHolderName = encryptedCardHolderName;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public void setEncrypted(boolean encrypted) {
        this.encrypted = encrypted;
    }

    public void encryptSensitiveFields(String encryptionKey) {
        try {
            if (cardNumber != null && !cardNumber.isEmpty()) {
                this.encryptedCardNumber = FieldEncryptionUtil.encrypt(cardNumber, encryptionKey);
            }
            if (cardHolderName != null && !cardHolderName.isEmpty()) {
                this.encryptedCardHolderName = FieldEncryptionUtil.encrypt(cardHolderName, encryptionKey);
            }
            this.encrypted = true;
        } catch (Exception e) {
            AlertManager.getInstance().fireAlert(AlertLevel.ERROR, AlertType.ENCRYPTION_ERROR,
                    "Failed to encrypt card information: " + e.getMessage());
            throw new RuntimeException("Card information encryption failed", e);
        }
    }

    public void encryptSensitiveFields() {
        encryptSensitiveFields(FieldEncryptionUtil.class.getName());
    }

    public void decryptSensitiveFields(String encryptionKey) {
        try {
            if (encryptedCardNumber != null && !encryptedCardNumber.isEmpty()) {
                this.cardNumber = FieldEncryptionUtil.decrypt(encryptedCardNumber, encryptionKey);
            }
            if (encryptedCardHolderName != null && !encryptedCardHolderName.isEmpty()) {
                this.cardHolderName = FieldEncryptionUtil.decrypt(encryptedCardHolderName, encryptionKey);
            }
        } catch (Exception e) {
            AlertManager.getInstance().fireAlert(AlertLevel.ERROR, AlertType.ENCRYPTION_ERROR,
                    "Failed to decrypt card information: " + e.getMessage());
            throw new RuntimeException("Card information decryption failed", e);
        }
    }

    public String getMaskedCardNumber() {
        return FieldEncryptionUtil.maskCardNumber(cardNumber);
    }

    @Override
    public String toString() {
        return new ToStringRequestBuilder(this)
                .append("cardAlias", cardAlias)
                .append("cardNumber", getMaskedCardNumber())
                .append("expireYear", expireYear)
                .append("expireMonth", expireMonth)
                .append("cardHolderName", cardHolderName)
                .append("metadata", metadata)
                .append("encrypted", encrypted)
                .toString();
    }
}
