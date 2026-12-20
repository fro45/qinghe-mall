package com.qinghe.mall.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    public static final BigDecimal FREIGHT = new BigDecimal("8.00");
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99.00");

    private Money() {
    }

    public static BigDecimal of(String value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal of(BigDecimal value) {
        if (value == null) {
            return ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal multiply(BigDecimal price, int quantity) {
        return of(price).multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal freightFor(BigDecimal goodsAmount) {
        if (of(goodsAmount).compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return ZERO;
        }
        return FREIGHT;
    }
}
