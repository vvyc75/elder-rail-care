package com.railcare.dto;

import lombok.Data;

@Data
public class FamilyLoginDTO {

    /** wx.login 拿到的 code */
    private String code;
    /** 备用：手机号，未配置微信 AppID 时用它生成 mock openid */
    private String phone;
}
