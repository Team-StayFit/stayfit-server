package com.stayfit.server.domain.loan.dto;

import com.stayfit.server.domain.loan.entity.LoanOption;
import com.stayfit.server.domain.loan.entity.LoanProduct;
import lombok.Builder;

import java.util.List;

public class LoanResponseDTO {

    @Builder
    public record LoanSearchResultList(
            Integer totalCount,
            List<ProductDetail> loans
    ) {}

    // 상품(Product) 상세 정보
    @Builder
    public record ProductDetail(
            String productId,
            String bankName,
            String productName,
            String loanType,
            String loanLimit,
            List<OptionDetail> options // N개의 옵션을 담는 리스트
    ) {
        public static ProductDetail of(LoanProduct product, List<OptionDetail> options) {
            return ProductDetail.builder()
                    .productId(product.getId()) // 엔티티의 id
                    .bankName(product.getBankName())
                    .productName(product.getProductName())
                    .loanType(product.getLoanType())
                    .loanLimit(product.getLoanLimit())
                    .options(options)
                    .build();
        }
    }

    // 옵션(Option) 상세 정보
    @Builder
    public record OptionDetail(
            Long optionId,
            String repaymentType,
            String rateType,
            Double lendRateMin,
            Double lendRateMax,
            Double lendRateAvg,
            String mortgageType
    ) {
        public static OptionDetail from(LoanOption option) {
            return OptionDetail.builder()
                    .optionId(option.getId())
                    .repaymentType(option.getRepaymentType())
                    .rateType(option.getRateType())
                    .lendRateMin(option.getLendRateMin())
                    .lendRateMax(option.getLendRateMax())
                    .lendRateAvg(option.getLendRateAvg())
                    .mortgageType(option.getMortgageType())
                    .build();
        }
    }
}
