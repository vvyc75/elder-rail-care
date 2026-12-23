package com.railcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.railcare.common.BizException;
import com.railcare.common.OrderStatus;
import com.railcare.dto.EventDTO;
import com.railcare.dto.OrderSubmitDTO;
import com.railcare.entity.CareOrder;
import com.railcare.entity.ElderProfile;
import com.railcare.entity.OrderEvent;
import com.railcare.mapper.CareOrderMapper;
import com.railcare.mapper.ElderProfileMapper;
import com.railcare.mapper.OrderEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CareOrderMapper orderMapper;
    private final ElderProfileMapper elderMapper;
    private final OrderEventMapper eventMapper;
    private final EventService eventService;
    private final MessageService messageService;

    /** 家属提交看护申请，返回工单号 */
    @Transactional
    public String submit(OrderSubmitDTO dto) {
        if (!dto.getTrainNo().matches("[GD]\\d{1,4}")) {
            throw new BizException("车次格式不正确，例如 G1234");
        }
        if (dto.getTravelDate().isBefore(LocalDate.now())) {
            throw new BizException("出行日期不能早于今天");
        }
        ElderProfile elder = elderMapper.selectById(dto.getElderId());
        if (elder == null) {
            throw new BizException("老人档案不存在，请先建立档案");
        }

        CareOrder o = new CareOrder();
        o.setOrderNo("RC" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                .format(LocalDateTime.now()) + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        o.setElderId(dto.getElderId());
        o.setFamilyOpenid(dto.getOpenid());
        o.setTrainNo(dto.getTrainNo());
        o.setDepartStation(dto.getDepartStation());
        o.setArriveStation(dto.getArriveStation());
        o.setTravelDate(dto.getTravelDate());
        o.setSeatNo(dto.getSeatNo());
        o.setContactName(dto.getContactName());
        o.setContactPhone(dto.getContactPhone());
        o.setStatus(OrderStatus.PENDING_REVIEW.name());
        orderMapper.insert(o);

        eventService.record(o.getOrderNo(), "SUBMIT", "家属提交看护申请", "家属", 0);
        return o.getOrderNo();
    }

    public CareOrder getByNo(String orderNo) {
        CareOrder o = orderMapper.selectOne(
                new LambdaQueryWrapper<CareOrder>().eq(CareOrder::getOrderNo, orderNo));
        if (o == null) {
            throw new BizException("工单不存在：" + orderNo);
        }
        return o;
    }

    /** 所有状态变更的唯一入口，防止绕过状态机 */
    @Transactional
    public CareOrder transfer(String orderNo, OrderStatus to, String operator, String note, int level) {
        CareOrder o = getByNo(orderNo);
        OrderStatus from = OrderStatus.valueOf(o.getStatus());
        if (!OrderStatus.canTransfer(from, to)) {
            throw new BizException("当前状态[" + from.getLabel() + "]不允许该操作");
        }
        o.setStatus(to.name());
        orderMapper.updateById(o);
        eventService.record(orderNo, to.name(), note, operator, level);

        if (to == OrderStatus.TERMINATED || level == 1) {
            messageService.push(o.getFamilyOpenid(), orderNo,
                    to == OrderStatus.TERMINATED ? "看护申请异常终止" : "紧急告警", note, level);
        }
        return o;
    }

    @Transactional
    public void reject(String orderNo, String reason, String operator) {
        if (reason == null || reason.isBlank()) {
            throw new BizException("驳回必须填写原因");
        }
        CareOrder o = transfer(orderNo, OrderStatus.TERMINATED, operator, "驳回：" + reason, 0);
        o.setRejectReason(reason);
        orderMapper.updateById(o);
        messageService.push(o.getFamilyOpenid(), orderNo, "申请被驳回", reason, 0);
    }

    @Transactional
    public void abnormal(String orderNo, EventDTO dto) {
        CareOrder o = getByNo(orderNo);
        OrderStatus st = OrderStatus.valueOf(o.getStatus());
        if (st == OrderStatus.COMPLETED || st == OrderStatus.TERMINATED) {
            throw new BizException("流程已结束，不能再登记异常");
        }
        String content = dto.getContent() == null || dto.getContent().isBlank()
                ? "老人身体不适，请立即处置" : dto.getContent();
        String op = dto.getOperator() == null ? "工作人员" : dto.getOperator();
        eventService.record(orderNo, "ABNORMAL", content, op, 1);
        messageService.push(o.getFamilyOpenid(), orderNo, "紧急告警：" + content, content, 1);
    }

    /** 后台一个接口处理：进站 / 巡视 / 异常 / 交接 */
    @Transactional
    public void handleEvent(String orderNo, EventDTO dto) {
        CareOrder o = getByNo(orderNo);
        OrderStatus st = OrderStatus.valueOf(o.getStatus());
        if (st == OrderStatus.COMPLETED || st == OrderStatus.TERMINATED) {
            throw new BizException("流程已结束，不能继续操作");
        }
        String op = dto.getOperator() == null ? "工作人员" : dto.getOperator();
        switch (dto.getType()) {
            case "CHECK_IN" -> transfer(orderNo, OrderStatus.IN_STATION, op, "进站确认，老人已到站候车", 0);
            case "PATROL" -> {
                String content = dto.getContent() == null ? "巡视正常，老人状态良好" : dto.getContent();
                if (st == OrderStatus.IN_STATION) {
                    transfer(orderNo, OrderStatus.IN_TRIP, op, content, 0);
                } else {
                    eventService.record(orderNo, "PATROL", content, op, 0);
                }
            }
            case "ABNORMAL" -> abnormal(orderNo, dto);
            case "HANDOVER" -> transfer(orderNo, OrderStatus.COMPLETED, op, "到站交接完成，行程结束", 0);
            default -> throw new BizException("未知事件类型：" + dto.getType());
        }
    }

    public List<CareOrder> listByFamily(String openid, String status) {
        LambdaQueryWrapper<CareOrder> q = new LambdaQueryWrapper<>();
        q.eq(CareOrder::getFamilyOpenid, openid);
        if (status != null && !status.isBlank()) {
            q.eq(CareOrder::getStatus, status);
        }
        q.orderByDesc(CareOrder::getCreatedAt);
        return orderMapper.selectList(q);
    }

    public Map<String, Object> detail(String orderNo) {
        CareOrder o = getByNo(orderNo);
        ElderProfile e = elderMapper.selectById(o.getElderId());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("order", o);
        m.put("elder", e);
        m.put("statusLabel", OrderStatus.valueOf(o.getStatus()).getLabel());
        m.put("events", eventService.list(orderNo));
        return m;
    }

    public Map<String, Object> adminList(String trainNo, String idCard, String status, int page, int size) {
        LambdaQueryWrapper<CareOrder> q = new LambdaQueryWrapper<>();
        if (trainNo != null && !trainNo.isBlank()) {
            q.like(CareOrder::getTrainNo, trainNo);
        }
        if (status != null && !status.isBlank()) {
            q.eq(CareOrder::getStatus, status);
        }
        if (idCard != null && !idCard.isBlank()) {
            ElderProfile e = elderMapper.selectOne(
                    new LambdaQueryWrapper<ElderProfile>().eq(ElderProfile::getIdCard, idCard));
            if (e == null) {
                return Map.of("total", 0, "records", List.of());
            }
            q.eq(CareOrder::getElderId, e.getId());
        }
        q.orderByDesc(CareOrder::getCreatedAt);
        Page<CareOrder> p = orderMapper.selectPage(new Page<>(page, size), q);

        List<Map<String, Object>> rows = p.getRecords().stream().map(o -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("order", o);
            ElderProfile e = elderMapper.selectById(o.getElderId());
            m.put("elderName", e == null ? "" : e.getName());
            m.put("elderPhone", e == null ? "" : e.getPhone());
            return m;
        }).toList();

        return Map.of("total", p.getTotal(), "records", rows);
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pendingReview", count("PENDING_REVIEW"));
        m.put("inStation", count("IN_STATION"));
        m.put("todayTrip", count("IN_TRIP"));
        List<OrderEvent> alerts = eventMapper.selectList(new LambdaQueryWrapper<OrderEvent>()
                .eq(OrderEvent::getEventType, "ABNORMAL")
                .eq(OrderEvent::getLevel, 1)
                .orderByDesc(OrderEvent::getCreatedAt)
                .last("limit 5"));
        m.put("alerts", alerts);
        return m;
    }

    private long count(String status) {
        return orderMapper.selectCount(
                new LambdaQueryWrapper<CareOrder>().eq(CareOrder::getStatus, status));
    }
}
