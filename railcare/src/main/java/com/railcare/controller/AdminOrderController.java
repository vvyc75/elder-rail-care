package com.railcare.controller;

import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.dto.EventDTO;
import com.railcare.dto.ReviewDTO;
import com.railcare.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "工作人员后台")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public Result<Map<String, Object>> list(@RequestParam(required = false) String trainNo,
                                            @RequestParam(required = false) String idCard,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(orderService.adminList(trainNo, idCard, status, page, size));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(orderService.dashboard());
    }

    @PostMapping("/orders/{orderNo}/review")
    public Result<Void> review(@PathVariable String orderNo, @RequestBody ReviewDTO dto) {
        if (dto.isPass()) {
            orderService.transfer(orderNo, com.railcare.common.OrderStatus.APPROVED, "工作人员", "审核通过", 0);
        } else {
            orderService.reject(orderNo, dto.getReason(), "工作人员");
        }
        return Result.ok();
    }

    @PostMapping("/orders/{orderNo}/events")
    public Result<Void> event(@PathVariable String orderNo, @RequestBody EventDTO dto) {
        orderService.handleEvent(orderNo, dto);
        return Result.ok();
    }
}
