package com.railcare.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.entity.SysDict;
import com.railcare.mapper.SysDictMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "数据字典")
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final SysDictMapper mapper;

    @GetMapping("/{type}")
    public Result<List<SysDict>> list(@PathVariable String type) {
        return Result.ok(mapper.selectList(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, type)
                .orderByAsc(SysDict::getSort)));
    }
}
