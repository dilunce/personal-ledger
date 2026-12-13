package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.auth.CurrentUser;
import com.ledger.common.BizException;
import com.ledger.common.PageResult;
import com.ledger.common.ResultCode;
import com.ledger.dto.BillQueryDTO;
import com.ledger.dto.BillSaveDTO;
import com.ledger.entity.LedgerBill;
import com.ledger.entity.LedgerCategory;
import com.ledger.mapper.LedgerBillMapper;
import com.ledger.mapper.LedgerCategoryMapper;
import com.ledger.service.BillService;
import com.ledger.vo.BillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final LedgerBillMapper billMapper;
    private final LedgerCategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BillVO create(BillSaveDTO dto) {
        LedgerCategory category = requireCategory(dto.getCategoryId());
        LedgerBill bill = new LedgerBill();
        bill.setUserId(CurrentUser.requireUserId());
        bill.setCategoryId(category.getId());
        bill.setType(category.getType());
        bill.setAmount(dto.getAmount());
        bill.setBillDate(dto.getBillDate());
        bill.setRemark(dto.getRemark());
        bill.setCreatedAt(LocalDateTime.now());
        bill.setUpdatedAt(LocalDateTime.now());
        billMapper.insert(bill);
        return toVO(bill, category);
    }

    @Override
    public PageResult<BillVO> page(BillQueryDTO query) {
        LambdaQueryWrapper<LedgerBill> wrapper = new LambdaQueryWrapper<LedgerBill>()
                .eq(LedgerBill::getUserId, CurrentUser.requireUserId())
                .orderByDesc(LedgerBill::getBillDate)
                .orderByDesc(LedgerBill::getId);
        if (StringUtils.hasText(query.getType())) {
            wrapper.eq(LedgerBill::getType, query.getType().toUpperCase());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(LedgerBill::getCategoryId, query.getCategoryId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(LedgerBill::getBillDate, query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le(LedgerBill::getBillDate, query.getEndDate());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(LedgerBill::getRemark, query.getKeyword());
        }

        Page<LedgerBill> page = billMapper.selectPage(
                new Page<>(query.getCurrent(), query.getSize()), wrapper);

        // 批量查分类，避免循环查询
        Set<Long> categoryIds = page.getRecords().stream()
                .map(LedgerBill::getCategoryId).collect(Collectors.toSet());
        Map<Long, LedgerCategory> categoryMap = categoryIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                        .collect(Collectors.toMap(LedgerCategory::getId, Function.identity()));

        List<BillVO> records = page.getRecords().stream()
                .map(bill -> toVO(bill, categoryMap.get(bill.getCategoryId())))
                .toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(),
                page.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BillSaveDTO dto) {
        LedgerBill bill = requireOwned(id);
        LedgerCategory category = requireCategory(dto.getCategoryId());
        bill.setCategoryId(category.getId());
        bill.setType(category.getType());
        bill.setAmount(dto.getAmount());
        bill.setBillDate(dto.getBillDate());
        bill.setRemark(dto.getRemark());
        bill.setUpdatedAt(LocalDateTime.now());
        billMapper.updateById(bill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireOwned(id);
        billMapper.deleteById(id);
    }

    private LedgerCategory requireCategory(Long categoryId) {
        LedgerCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(ResultCode.NOT_FOUND, "分类不存在");
        }
        if (!category.getUserId().equals(CurrentUser.requireUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return category;
    }

    private LedgerBill requireOwned(Long id) {
        LedgerBill bill = billMapper.selectById(id);
        if (bill == null) {
            throw new BizException(ResultCode.NOT_FOUND, "账单不存在");
        }
        if (!bill.getUserId().equals(CurrentUser.requireUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return bill;
    }

    private BillVO toVO(LedgerBill bill, LedgerCategory category) {
        BillVO vo = new BillVO();
        BeanUtils.copyProperties(bill, vo);
        vo.setCategoryName(category == null ? null : category.getName());
        return vo;
    }
}
