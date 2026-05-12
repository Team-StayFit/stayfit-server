package com.stayfit.server.domain.property.controller;

import com.stayfit.server.global.apiPayload.ApiResponse;
import com.stayfit.server.global.apiPayload.code.GeneralErrorCode;
import com.stayfit.server.global.apiPayload.code.GeneralSuccessCode;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/properties")
public class PropertyBatchController implements PropertyBatchControllerDocs{

    private final JobLauncher asyncJobLauncher;
    private final Job importAptTradeJob;
    private final Job importAptRentJob;

    @Override
    @PostMapping("/trade")
    public ApiResponse<String> runTradeBatch(
            @RequestParam String dealYMD
    ) {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("dealYMD", dealYMD) // "202403" 같은 날짜만 주입
                    .addLong("time", System.currentTimeMillis()) // 중복 실행 방지용 타임스탬프
                    .toJobParameters();

            asyncJobLauncher.run(importAptTradeJob, jobParameters);
            return ApiResponse.onSuccess(GeneralSuccessCode.OK, "전국 실거래 데이터 수집 배치 작업이 시작되었습니다. (대상날짜: " + dealYMD + ")");
        } catch (Exception e) {
            return ApiResponse.onFailure(GeneralErrorCode.INTERNAL_SERVER_ERROR, "배치 작업 실패");
        }
    }

    // --- 전월세 데이터 수집 API 추가 ---
    @Override
    @PostMapping("/rent")
    public ApiResponse<String> runRentBatch(
            @RequestParam String dealYMD
    ) {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("dealYMD", dealYMD) // "202603"
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();

            asyncJobLauncher.run(importAptRentJob, jobParameters);
            return ApiResponse.onSuccess(GeneralSuccessCode.OK, "아파트 전월세 실거래 데이터 수집 배치 시작: " + dealYMD);
        } catch (Exception e) {
            return ApiResponse.onFailure(GeneralErrorCode.INTERNAL_SERVER_ERROR, "전월세 배치 작업 실패");
        }
    }
}
