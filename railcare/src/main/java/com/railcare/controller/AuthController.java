package com.railcare.controller;

import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.dto.FamilyLoginDTO;
import com.railcare.dto.StaffLoginDTO;
import com.railcare.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "认证登录")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/staff/login")
    public Result<Map<String, Object>> staffLogin(@RequestBody @Valid StaffLoginDTO dto) {
        return Result.ok(authService.staffLogin(dto.getUsername(), dto.getPassword()));
    }

    @PostMapping("/family/login")
    public Result<Map<String, Object>> familyLogin(@RequestBody FamilyLoginDTO dto) {
        return Result.ok(authService.familyLogin(dto.getCode(), dto.getPhone()));
    }
}
