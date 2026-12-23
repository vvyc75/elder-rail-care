package com.railcare.controller;

import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.entity.ElderProfile;
import com.railcare.service.ElderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "家属端-老人档案")
@RestController
@RequestMapping("/api/elders")
@RequiredArgsConstructor
public class ElderController {

    private final ElderService elderService;

    @GetMapping
    public Result<List<ElderProfile>> list(@RequestParam(required = false) String openid) {
        return Result.ok(elderService.list(openid));
    }

    @GetMapping("/{id}")
    public Result<ElderProfile> get(@PathVariable Long id) {
        return Result.ok(elderService.get(id));
    }

    @PostMapping
    public Result<ElderProfile> save(@RequestBody @Valid ElderProfile elder) {
        return Result.ok(elderService.save(elder));
    }
}
