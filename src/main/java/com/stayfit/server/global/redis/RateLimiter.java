package com.stayfit.server.global.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimiter {
    
    private final StringRedisTemplate redisTemplate;
    
    // 하루 최대 허용 횟수
    private static final int MAX_REQUESTS = 100;
    
    public boolean isAllowed(Long userId) {
        // 1. 레디스에 저장할 Key 이름 만들기 (예: rate_limit:user:123)
        String key = "rate_limit:user:" + userId;

        // 2. incr 설정
        // 위 키가 redis에 없으면 1로 초기화, 있으면 기존 값에 +1
        Long count = redisTemplate.opsForValue().increment(key);

        // 3. 오늘 처음 요청이면 count == 1
        if (count != null && count ==1) {
            redisTemplate.expire(key, Duration.ofHours(24));
        }

        // 4. 증가한 count가 제한 횟수 이하면 통과, 아니면 false
        return count != null && count <= MAX_REQUESTS;
    }
}
