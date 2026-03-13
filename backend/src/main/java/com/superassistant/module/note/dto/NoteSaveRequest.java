package com.superassistant.module.note.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class NoteSaveRequest {
    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 255, message = "标题最多255字符")
    private String title;

    private String content;

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
