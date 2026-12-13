package com.ledger.service;

import com.ledger.vo.CategoryStatVO;
import com.ledger.vo.MonthlyStatVO;

import java.time.LocalDate;
import java.util.List;

public interface StatsService {

    MonthlyStatVO monthly(String month);

    List<CategoryStatVO> categories(LocalDate startDate, LocalDate endDate);
}
