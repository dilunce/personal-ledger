package com.ledger.controller;

import com.ledger.common.Result;
import com.ledger.service.StatsService;
import com.ledger.vo.CategoryStatVO;
import com.ledger.vo.MonthlyStatVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "04-统计")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "月度统计", description = "收入、支出、结余、笔数；month 格式 yyyy-MM")
    @GetMapping("/monthly")
    public Result<MonthlyStatVO> monthly(@RequestParam(required = false) String month) {
        return Result.success(statsService.monthly(month));
    }

    @Operation(summary = "分类占比", description = "按分类分组的金额与占比")
    @GetMapping("/categories")
    public Result<List<CategoryStatVO>> categories(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statsService.categories(startDate, endDate));
    }
}
