package com.ledger.service;

import com.ledger.common.PageResult;
import com.ledger.dto.BillQueryDTO;
import com.ledger.dto.BillSaveDTO;
import com.ledger.vo.BillVO;

public interface BillService {

    BillVO create(BillSaveDTO dto);

    PageResult<BillVO> page(BillQueryDTO query);

    void update(Long id, BillSaveDTO dto);

    void delete(Long id);
}
