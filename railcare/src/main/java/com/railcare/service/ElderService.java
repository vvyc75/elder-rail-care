package com.railcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.common.BizException;
import com.railcare.entity.ElderProfile;
import com.railcare.mapper.ElderProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ElderService {

    private final ElderProfileMapper mapper;

    public List<ElderProfile> list(String openid) {
        LambdaQueryWrapper<ElderProfile> q = new LambdaQueryWrapper<>();
        if (openid != null && !openid.isBlank()) {
            q.eq(ElderProfile::getFamilyOpenid, openid);
        }
        q.orderByDesc(ElderProfile::getId);
        return mapper.selectList(q);
    }

    public ElderProfile save(ElderProfile e) {
        if (e.getId() == null) {
            ElderProfile exist = mapper.selectOne(new LambdaQueryWrapper<ElderProfile>()
                    .eq(ElderProfile::getIdCard, e.getIdCard()));
            if (exist != null) {
                throw new BizException("该身份证已建立档案，请直接选择已有档案");
            }
            mapper.insert(e);
        } else {
            mapper.updateById(e);
        }
        return e;
    }

    public ElderProfile get(Long id) {
        ElderProfile e = mapper.selectById(id);
        if (e == null) {
            throw new BizException("老人档案不存在");
        }
        return e;
    }
}
