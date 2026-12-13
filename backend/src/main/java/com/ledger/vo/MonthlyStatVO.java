package com.ledger.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 月度统计：收入、支出、结余、笔数。
 */
@Data
public class MonthlyStatVO {

    private BigDecimal income;

    private BigDecimal expense;

    private BigDecimal balance;

    private Long billCount;
}
