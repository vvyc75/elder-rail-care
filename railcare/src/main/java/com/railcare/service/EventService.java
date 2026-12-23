package com.railcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.entity.OrderEvent;
import com.railcare.mapper.OrderEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final OrderEventMapper mapper;

    public void record(String orderNo, String type, String content, String operator, int level) {
        OrderEvent e = new OrderEvent();
        e.setOrderNo(orderNo);
        e.setEventType(type);
        e.setContent(content);
        e.setOperator(operator);
        e.setLevel(level);
        mapper.insert(e);
    }

    public List<OrderEvent> list(String orderNo) {
        return mapper.selectList(new LambdaQueryWrapper<OrderEvent>()
                .eq(OrderEvent::getOrderNo, orderNo)
                .orderByAsc(OrderEvent::getCreatedAt));
    }
}
