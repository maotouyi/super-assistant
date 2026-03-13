package com.superassistant.module.bookmark.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class BookmarkSaveRequest {
    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 255, message = "标题最多255字符")
    private String title;

    @NotBlank(message = "URL不能为空")
    @Size(max = 2048, message = "URL最多2048字符")
    private String url;

    @Size(max = 500, message = "描述最多500字符")
    private String description;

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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
