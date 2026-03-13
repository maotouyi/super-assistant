package com.superassistant.module.schedule.dto;

import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

public class ScheduleSaveRequest {
    @NotNull(message = "任务日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate taskDate;

    @NotBlank(message = "任务内容不能为空")
    @Size(max = 500, message = "任务内容最多500字符")
    private String content;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "优先级颜色格式应为#RRGGBB")
    private String priorityColor;

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPriorityColor() {
        return priorityColor;
    }

    public void setPriorityColor(String priorityColor) {
        this.priorityColor = priorityColor;
    }
}
