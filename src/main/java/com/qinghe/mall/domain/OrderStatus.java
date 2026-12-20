package com.qinghe.mall.domain;

public enum OrderStatus {
    PENDING_PAY("待支付"),
    PAID("已支付/待发货"),
    SHIPPED("已发货"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
