package com.stayfit.server.global.config;

import com.stayfit.server.global.auth.jwt.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling // 스케줄링 활성화를 설정 클래스로 가져옴
@RequiredArgsConstructor
public class ScheduleConfig {

    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * 매일 새벽 3시에 만료된 리프레시 토큰을 자동으로 삭제합니다.
     * cron = "초 분 시 일 월 요일"
     */
    @Transactional
    @Scheduled(cron = "0 0 3 * * *")
    public void refreshEntityTtlSchedule() {
        String now = String.valueOf(System.currentTimeMillis());
        refreshTokenRepository.deleteByExpirationBefore(now);

        // 로그를 남겨두면 나중에 운영할 때 확인하기 좋습니다.
        log.info("Expired RefreshTokens cleaned up at: {}", now);
    }
}
