package com.superassistant.module.note.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class NoteCategorySaveRequest {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称最多50字符")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
