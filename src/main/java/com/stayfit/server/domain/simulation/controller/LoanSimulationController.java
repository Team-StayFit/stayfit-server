package com.stayfit.server.domain.simulation.controller;

import com.stayfit.server.domain.loan.controller.LoanProductControllerDocs;
import com.stayfit.server.domain.loan.entity.LoanOption;
import com.stayfit.server.domain.loan.repository.LoanOptionRepository;
import com.stayfit.server.domain.loan.repository.LoanProductRepository;
import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import com.stayfit.server.domain.simulation.dto.LoanSimulationReqDTO;
import com.stayfit.server.domain.simulation.dto.LoanSimulationResponseDTO;
import com.stayfit.server.domain.simulation.service.LoanSimulationService;
import com.stayfit.server.domain.user.entity.UserFinance;
import com.stayfit.server.domain.user.repository.UserFinanceRepository;
import com.stayfit.server.global.auth.principal.PrincipalDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/simulations")
public class LoanSimulationController implements LoanSimulationControllerDocs {

    private final LoanSimulationService loanSimulationService;
    private final UserFinanceRepository userFinanceRepository;
    private final PropertyRepository propertyRepository;
    private final LoanOptionRepository loanOptionRepository;

    /**
     * 대출 시뮬레이션 계산 API
     * POST /api/v1/simulations/calculate
     */
    @Override
    @PostMapping("/calculate")
    public ResponseEntity<LoanSimulationResponseDTO.Result> calculateLoan(
            @Valid @RequestBody LoanSimulationReqDTO.Calculate request,
            @AuthenticationPrincipal PrincipalDetails principal
    ) {
        // 1. 유저 ID
        Long currentUserId = principal.getUserId();
        // 2. 필수 데이터 조회
        UserFinance userFinance = userFinanceRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("사용자의 금융 정보가 등록되지 않았습니다."));

        Property property = propertyRepository.findById(request.propertyId())
                .orElseThrow(() -> new IllegalArgumentException("해당 부동산 정보를 찾을 수 없습니다."));

        LoanOption option = loanOptionRepository.findById(request.optionId())
                .orElseThrow(() -> new IllegalArgumentException("해당 대출 상품 옵션을 찾을 수 없습니다."));

        // 3. 시뮬레이션 실행
        LoanSimulationResponseDTO.Result result = loanSimulationService.simulate(userFinance, property, option);

        return ResponseEntity.ok(result);
    }
}
