package com.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收支分类实体，对应 ledger_category 表。
 */
@Data
@TableName("ledger_category")
public class LedgerCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 分类名称 */
    private String name;

    /** INCOME 收入 / EXPENSE 支出 */
    private String type;

    private Integer sortNo;

    private LocalDateTime createdAt;
}
