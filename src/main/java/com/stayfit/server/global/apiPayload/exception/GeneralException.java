package com.stayfit.server.global.apiPayload.exception;

import com.stayfit.server.global.apiPayload.code.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GeneralException extends  RuntimeException{

    private final BaseErrorCode code;
}
