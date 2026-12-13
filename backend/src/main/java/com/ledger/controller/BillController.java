package com.ledger.controller;

import com.ledger.common.PageResult;
import com.ledger.common.Result;
import com.ledger.dto.BillQueryDTO;
import com.ledger.dto.BillSaveDTO;
import com.ledger.service.BillService;
import com.ledger.vo.BillVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "03-账单")
@Validated
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @Operation(summary = "记一笔")
    @PostMapping
    public Result<BillVO> create(@Valid @RequestBody BillSaveDTO dto) {
        return Result.success(billService.create(dto));
    }

    @Operation(summary = "账单分页", description = "类型/分类/日期区间/备注关键字")
    @GetMapping
    public Result<PageResult<BillVO>> page(@Valid BillQueryDTO query) {
        return Result.success(billService.page(query));
    }

    @Operation(summary = "修改账单")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BillSaveDTO dto) {
        billService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除账单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        billService.delete(id);
        return Result.success();
    }
}
