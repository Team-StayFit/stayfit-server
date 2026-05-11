package com.stayfit.server.domain.simulation.dto;

import com.stayfit.server.domain.simulation.enums.SimulationType;
import jakarta.validation.constraints.NotNull;

public class LoanSimulationReqDTO {

    public record Calculate(
            @NotNull Long propertyId,    // 대상 부동산 ID
            @NotNull Long optionId,      // 선택한 대출 옵션 ID
            @NotNull SimulationType type // MORTGAGE(매매) 또는 DEPOSIT(전세)
    ) {}
}
