package com.railcare.dto;

import lombok.Data;

@Data
public class EventDTO {

    /** CHECK_IN 进站确认 / PATROL 巡视 / ABNORMAL 异常 / HANDOVER 到站交接 */
    private String type;
    private String content;
    private String operator;
}
