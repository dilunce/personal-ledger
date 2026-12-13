package com.ledger.service;

import com.ledger.dto.CategorySaveDTO;
import com.ledger.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    List<CategoryVO> list(String type);

    CategoryVO create(CategorySaveDTO dto);

    void update(Long id, CategorySaveDTO dto);

    void delete(Long id);
}
