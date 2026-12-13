package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 账单实体，对应 ledger_bill 表。
 */
@Data
@TableName("ledger_bill")
public class LedgerBill {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long categoryId;

    /** INCOME 收入 / EXPENSE 支出 */
    private String type;

    private BigDecimal amount;

    private LocalDate billDate;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
