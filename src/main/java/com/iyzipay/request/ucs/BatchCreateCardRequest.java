package com.iyzipay.request.ucs;

import com.iyzipay.Request;
import com.iyzipay.ToStringRequestBuilder;
import com.iyzipay.model.CardInformation;

import java.util.List;

public class BatchCreateCardRequest extends Request {

    private String externalId;
    private String email;
    private String cardUserKey;
    private List<CardInformation> cards;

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

    public List<CardInformation> getCards() {
        return cards;
    }

    public void setCards(List<CardInformation> cards) {
        this.cards = cards;
    }

    @Override
    public String toString() {
        return new ToStringRequestBuilder(this)
                .appendSuper(super.toString())
                .append("externalId", externalId)
                .append("email", email)
                .append("cardUserKey", cardUserKey)
                .append("cards", cards)
                .toString();
    }
}
