package com.iyzipay.request.ucs;

import com.iyzipay.Request;
import com.iyzipay.ToStringRequestBuilder;

import java.util.List;

public class BatchCardBlacklistRequest extends Request {

    private List<String> cardTokens;
    private String cardUserKey;

    public List<String> getCardTokens() {
        return cardTokens;
    }

    public void setCardTokens(List<String> cardTokens) {
        this.cardTokens = cardTokens;
    }

    public String getCardUserKey() {
        return cardUserKey;
    }

    public void setCardUserKey(String cardUserKey) {
        this.cardUserKey = cardUserKey;
    }

    @Override
    public String toString() {
        return new ToStringRequestBuilder(this)
                .appendSuper(super.toString())
                .append("cardTokens", cardTokens)
                .append("cardUserKey", cardUserKey)
                .toString();
    }
}
