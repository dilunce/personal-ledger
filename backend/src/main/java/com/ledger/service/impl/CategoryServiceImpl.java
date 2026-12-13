package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.auth.CurrentUser;
import com.ledger.common.BizException;
import com.ledger.common.ResultCode;
import com.ledger.dto.CategorySaveDTO;
import com.ledger.entity.LedgerBill;
import com.ledger.entity.LedgerCategory;
import com.ledger.mapper.LedgerBillMapper;
import com.ledger.mapper.LedgerCategoryMapper;
import com.ledger.service.CategoryService;
import com.ledger.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final LedgerCategoryMapper categoryMapper;
    private final LedgerBillMapper billMapper;

    @Override
    public List<CategoryVO> list(String type) {
        LambdaQueryWrapper<LedgerCategory> wrapper = new LambdaQueryWrapper<LedgerCategory>()
                .eq(LedgerCategory::getUserId, CurrentUser.requireUserId())
                .orderByAsc(LedgerCategory::getSortNo)
                .orderByAsc(LedgerCategory::getId);
        if (StringUtils.hasText(type)) {
            wrapper.eq(LedgerCategory::getType, type.toUpperCase());
        }
        return categoryMapper.selectList(wrapper).stream().map(this::toVO).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryVO create(CategorySaveDTO dto) {
        LedgerCategory category = new LedgerCategory();
        category.setUserId(CurrentUser.requireUserId());
        category.setName(dto.getName());
        category.setType(dto.getType());
        category.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        try {
            categoryMapper.insert(category);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCode.CONFLICT, "同类型下已存在同名分类");
        }
        return toVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CategorySaveDTO dto) {
        LedgerCategory category = requireOwned(id);
        category.setName(dto.getName());
        category.setType(dto.getType());
        category.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        try {
            categoryMapper.updateById(category);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCode.CONFLICT, "同类型下已存在同名分类");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireOwned(id);
        // 分类下还有账单时不允许删除，避免破坏数据关系
        Long count = billMapper.selectCount(new LambdaQueryWrapper<LedgerBill>()
                .eq(LedgerBill::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BizException(ResultCode.CONFLICT, "该分类下还有账单，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    private LedgerCategory requireOwned(Long id) {
        LedgerCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException(ResultCode.NOT_FOUND, "分类不存在");
        }
        if (!category.getUserId().equals(CurrentUser.requireUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return category;
    }

    private CategoryVO toVO(LedgerCategory category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setType(category.getType());
        vo.setSortNo(category.getSortNo());
        return vo;
    }
}
