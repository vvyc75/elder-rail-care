package com.railcare;

import com.railcare.common.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void 待审核不能直接跳到行程完成() {
        assertFalse(OrderStatus.canTransfer(OrderStatus.PENDING_REVIEW, OrderStatus.COMPLETED));
    }

    @Test
    void 正常流程可以逐级流转() {
        assertTrue(OrderStatus.canTransfer(OrderStatus.PENDING_REVIEW, OrderStatus.APPROVED));
        assertTrue(OrderStatus.canTransfer(OrderStatus.APPROVED, OrderStatus.IN_STATION));
        assertTrue(OrderStatus.canTransfer(OrderStatus.IN_STATION, OrderStatus.IN_TRIP));
        assertTrue(OrderStatus.canTransfer(OrderStatus.IN_TRIP, OrderStatus.COMPLETED));
    }

    @Test
    void 行程中可以异常终止() {
        assertTrue(OrderStatus.canTransfer(OrderStatus.IN_TRIP, OrderStatus.TERMINATED));
    }

    @Test
    void 已完成不能再次流转() {
        assertFalse(OrderStatus.canTransfer(OrderStatus.COMPLETED, OrderStatus.TERMINATED));
        assertFalse(OrderStatus.canTransfer(OrderStatus.COMPLETED, OrderStatus.IN_TRIP));
    }
}
