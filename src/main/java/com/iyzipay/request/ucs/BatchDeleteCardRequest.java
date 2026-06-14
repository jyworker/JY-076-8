package com.iyzipay.request.ucs;

import com.iyzipay.Request;
import com.iyzipay.ToStringRequestBuilder;

import java.util.List;

public class BatchDeleteCardRequest extends Request {

    private String cardUserKey;
    private List<String> cardTokens;

    public String getCardUserKey() {
        return cardUserKey;
    }

    public void setCardUserKey(String cardUserKey) {
        this.cardUserKey = cardUserKey;
    }

    public List<String> getCardTokens() {
        return cardTokens;
    }

    public void setCardTokens(List<String> cardTokens) {
        this.cardTokens = cardTokens;
    }

    @Override
    public String toString() {
        return new ToStringRequestBuilder(this)
                .appendSuper(super.toString())
                .append("cardUserKey", cardUserKey)
                .append("cardTokens", cardTokens)
                .toString();
    }
}
