package com.stayfit.server.domain.loan.enums;

import lombok.Getter;

public enum FinanceGroup {

    BANK("020000", "은행");
//    INSURANCE("050000", "보험");

    @Getter
    private final String code;
    private final String description;

    FinanceGroup(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
