package com.railcare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("care_order")
public class CareOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long elderId;
    private String familyOpenid;
    private String trainNo;
    private String departStation;
    private String arriveStation;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate travelDate;

    private String seatNo;
    private String contactName;
    private String contactPhone;
    private String status;
    private String rejectReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
