package com.superassistant.module.schedule.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class ScheduleStatusUpdateRequest {
    @NotNull(message = "状态不能为空")
    @Min(value = 1, message = "状态仅支持1或2")
    @Max(value = 2, message = "状态仅支持1或2")
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
