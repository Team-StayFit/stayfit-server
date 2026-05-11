package com.stayfit.server.domain.loan.service;

import com.stayfit.server.domain.loan.dto.LoanReqDTO;
import com.stayfit.server.domain.loan.dto.LoanResponseDTO;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import com.stayfit.server.domain.loan.repository.LoanProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanProductRepository loanProductRepository;

    @Transactional(readOnly = true)
    public LoanResponseDTO.LoanSearchResultList searchLoanProducts(LoanReqDTO.LoanSearchCondition condition) {

        // QueryDSL 레포지토리를 통해 동적 필터링된 엔티티 리스트 조회
        List<LoanProduct> products = loanProductRepository.searchLoans(condition);

        // stream을 통해 entity -> dto 변환
        List<LoanResponseDTO.ProductDetail> productDetails = products.stream()
                .map(product -> {
                    List<LoanResponseDTO.OptionDetail> optionDetails = product.getOptions().stream()
                            .map(LoanResponseDTO.OptionDetail::from)
                            .toList();

                    return LoanResponseDTO.ProductDetail.of(product, optionDetails);
                })
                .toList();

        return LoanResponseDTO.LoanSearchResultList.builder()
                .totalCount(productDetails.size())
                .loans(productDetails)
                .build();
    }
}
