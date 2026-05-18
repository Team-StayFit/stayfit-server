package com.stayfit.server.domain.user.service;

import com.stayfit.server.domain.user.dto.UserFinanceReqDTO;
import com.stayfit.server.domain.user.dto.UserFinanceResDTO;
import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.entity.UserFinance;
import com.stayfit.server.domain.user.repository.UserFinanceRepository;
import com.stayfit.server.domain.user.repository.UserRepository;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserFinanceService {

    private final UserRepository userRepository;
    private final UserFinanceRepository userFinanceRepository;

    @Transactional
    public UserFinanceResDTO.UserFinanceDetailResult upsertFinanceInfo(Long userId, UserFinanceReqDTO.UpdateUserFinanceRequest dto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        UserFinance userFinance = userFinanceRepository.findById(userId)
                .orElseGet(() -> userFinanceRepository.save(
                        UserFinance.builder()
                                .user(user)
                                .capital(0L)
                                .annualIncome(0L)
                                .totalDebtAmount(0L)
                                .monthlyRepayment(0L)
                                .isHomeOwner(false)
                                .build()
                ));

        userFinance.updateFinanceInfo(dto.capital(), dto.annualIncome(), dto.totalDebtAmount(), dto.monthlyRepayment(), dto.isHomeOwner());

        return UserFinanceResDTO.UserFinanceDetailResult.from(userFinance);
    }

    @Transactional(readOnly = true)
    public UserFinanceResDTO.UserFinanceDetailResult getFinanceInfo(Long userId) {
        UserFinance userFinance = userFinanceRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(GeneralErrorCode.NOT_FOUND));

        return UserFinanceResDTO.UserFinanceDetailResult.from(userFinance);
    }
}
