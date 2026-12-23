package com.railcare.controller;

import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.dto.OrderSubmitDTO;
import com.railcare.entity.CareOrder;
import com.railcare.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "家属端-看护工单")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Map<String, String>> submit(@RequestBody @Valid OrderSubmitDTO dto) {
        String orderNo = orderService.submit(dto);
        return Result.ok(Map.of("orderNo", orderNo));
    }

    @GetMapping
    public Result<List<CareOrder>> list(@RequestParam String openid,
                                        @RequestParam(required = false) String status) {
        return Result.ok(orderService.listByFamily(openid, status));
    }

    @GetMapping("/{orderNo}")
    public Result<Map<String, Object>> detail(@PathVariable String orderNo) {
        return Result.ok(orderService.detail(orderNo));
    }
}
