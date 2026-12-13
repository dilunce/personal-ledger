package com.ledger.service.impl;

import com.ledger.auth.CurrentUser;
import com.ledger.common.BizException;
import com.ledger.common.ResultCode;
import com.ledger.mapper.LedgerBillMapper;
import com.ledger.service.StatsService;
import com.ledger.vo.CategoryStatVO;
import com.ledger.vo.MonthlyStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final LedgerBillMapper billMapper;

    @Override
    public MonthlyStatVO monthly(String month) {
        String value = (month == null || month.isBlank()) ? YearMonth.now().toString() : month;
        if (!value.matches("\\d{4}-\\d{2}")) {
            throw new BizException(ResultCode.PARAM_ERROR, "月份格式应为 yyyy-MM");
        }
        MonthlyStatVO vo = billMapper.selectMonthly(CurrentUser.requireUserId(), value);
        if (vo == null) {
            vo = new MonthlyStatVO();
        }
        if (vo.getIncome() == null) {
            vo.setIncome(BigDecimal.ZERO);
        }
        if (vo.getExpense() == null) {
            vo.setExpense(BigDecimal.ZERO);
        }
        if (vo.getBillCount() == null) {
            vo.setBillCount(0L);
        }
        vo.setBalance(vo.getIncome().subtract(vo.getExpense()));
        return vo;
    }

    @Override
    public List<CategoryStatVO> categories(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        if (start.isAfter(end)) {
            throw new BizException(ResultCode.PARAM_ERROR, "开始日期不能晚于结束日期");
        }
        List<CategoryStatVO> list = billMapper.selectCategoryStats(
                CurrentUser.requireUserId(), start, end);

        // 按类型汇总总额，用于计算占比
        Map<String, BigDecimal> totals = list.stream().collect(Collectors.groupingBy(
                CategoryStatVO::getType,
                Collectors.reducing(BigDecimal.ZERO, CategoryStatVO::getAmount, BigDecimal::add)));
        for (CategoryStatVO item : list) {
            BigDecimal total = totals.getOrDefault(item.getType(), BigDecimal.ZERO);
            item.setPercent(total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : item.getAmount().multiply(new BigDecimal("100"))
                            .divide(total, 2, RoundingMode.HALF_UP));
        }
        return list;
    }
}
