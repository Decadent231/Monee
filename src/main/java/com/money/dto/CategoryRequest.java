package com.money.dto;

import jakarta.validation.constraints.*;

public class CategoryRequest {
    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "^(expense|income)$", message = "类型必须是expense或income")
    private String type;

    @Size(max = 50, message = "图标不能超过50字符")
    private String icon;

    @NotBlank(message = "名称不能为空")
    @Size(max = 50, message = "名称不能超过50字符")
    private String name;

    @Size(max = 200, message = "描述不能超过200字符")
    private String description;

    private Integer sort = 0;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
