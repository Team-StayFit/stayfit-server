package com.stayfit.server.domain.loan.repository;

import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.entity.LoanProduct;

import java.util.List;

public interface LoanProductRepositoryCustom {
    List<LoanProduct> searchLoans(LoanReqDTO.LoanSearchCondition condition);
}
