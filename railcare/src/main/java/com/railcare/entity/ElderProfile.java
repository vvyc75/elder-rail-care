package com.railcare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("elder_profile")
public class ElderProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private Integer gender;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    private String phone;
    private String medicalHistory;
    private String allergy;
    private String mobility;
    private String familyOpenid;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
