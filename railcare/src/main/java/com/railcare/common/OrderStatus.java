package com.railcare.common;

/**
 * 工单状态机，全系统唯一口径。
 * PENDING_REVIEW -> APPROVED -> IN_STATION -> IN_TRIP -> COMPLETED
 * 任意未完成状态 -> TERMINATED
 */
public enum OrderStatus {

    PENDING_REVIEW("待审核"),
    APPROVED("审核通过"),
    IN_STATION("站内看护中"),
    IN_TRIP("行程进行中"),
    COMPLETED("行程完成"),
    TERMINATED("异常终止");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static boolean canTransfer(OrderStatus from, OrderStatus to) {
        if (to == TERMINATED) {
            return from != COMPLETED && from != TERMINATED;
        }
        return switch (from) {
            case PENDING_REVIEW -> to == APPROVED;
            case APPROVED -> to == IN_STATION;
            case IN_STATION -> to == IN_TRIP;
            case IN_TRIP -> to == COMPLETED;
            default -> false;
        };
    }
}
