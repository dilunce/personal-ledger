package com.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.entity.LedgerBill;
import com.ledger.vo.CategoryStatVO;
import com.ledger.vo.MonthlyStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 账单 Mapper：单表 CRUD 用 BaseMapper，统计用聚合 SQL。
 */
@Mapper
public interface LedgerBillMapper extends BaseMapper<LedgerBill> {

    @Select("""
            SELECT COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS income,
                   COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS expense,
                   COUNT(*) AS bill_count
            FROM ledger_bill
            WHERE user_id = #{userId} AND DATE_FORMAT(bill_date, '%Y-%m') = #{month}
            """)
    MonthlyStatVO selectMonthly(@Param("userId") Long userId, @Param("month") String month);

    @Select("""
            SELECT c.name AS category_name, b.type AS type, SUM(b.amount) AS amount
            FROM ledger_bill b
            JOIN ledger_category c ON c.id = b.category_id
            WHERE b.user_id = #{userId} AND b.bill_date BETWEEN #{start} AND #{end}
            GROUP BY c.id, c.name, b.type
            ORDER BY amount DESC
            """)
    List<CategoryStatVO> selectCategoryStats(@Param("userId") Long userId,
                                             @Param("start") LocalDate start,
                                             @Param("end") LocalDate end);
}
