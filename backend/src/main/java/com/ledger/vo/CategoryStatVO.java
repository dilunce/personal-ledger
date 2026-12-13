package com.ledger.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分类统计（按分类分组的金额与占比）。
 */
@Data
public class CategoryStatVO {

    private String categoryName;

    private String type;

    private BigDecimal amount;

    /** 占同类型总额的百分比 */
    private BigDecimal percent;
}
