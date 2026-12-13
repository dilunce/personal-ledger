package com.ledger.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategorySaveDTO {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称过长")
    private String name;

    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "INCOME|EXPENSE", message = "类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Min(value = 0, message = "排序号不能为负数")
    @Max(value = 999, message = "排序号过大")
    private Integer sortNo = 0;
}
