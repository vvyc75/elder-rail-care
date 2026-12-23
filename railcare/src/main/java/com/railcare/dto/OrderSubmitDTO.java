package com.railcare.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data
public class OrderSubmitDTO {

    @NotBlank(message = "openid 不能为空")
    private String openid;

    @NotNull(message = "请选择老人档案")
    private Long elderId;

    @NotBlank(message = "车次不能为空")
    private String trainNo;

    private String departStation;
    private String arriveStation;

    @NotNull(message = "出行日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate travelDate;

    private String seatNo;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;
}
