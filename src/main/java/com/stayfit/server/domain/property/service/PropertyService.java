package com.stayfit.server.domain.property.service;

import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;
import com.stayfit.server.domain.property.entity.Property;
import com.stayfit.server.domain.property.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String RANKING_KEY = "ranking:properties";

    @Transactional(readOnly = true)
    public PropertyResponseDTO.PropertySearchResultList searchProperties(PropertyReqDTO.PropertySearchCondition condition) {
        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchProperties(condition);
        
        // 레디스 추가: 검색된 매물들의 인기 점수 실시간 누적
        if (properties != null && !properties.isEmpty()) {
            for (PropertyResponseDTO.PropertyInfo property : properties) {
                String propertyId = String.valueOf(property.propertyId());

                redisTemplate.opsForZSet().incrementScore(RANKING_KEY, propertyId, 1.0);
            }
            redisTemplate.expire(RANKING_KEY, Duration.ofDays(7));
        }

        return PropertyResponseDTO.PropertySearchResultList.builder()
                .totalCount(properties.size())
                .properties(properties)
                .build();
    }

    @Cacheable(value = "top5Properties", key="'ranking'")
    @Transactional(readOnly = true)
    public PropertyResponseDTO.PropertySearchResultList getTop5Properties() {
        // 레디스 sorted set에서 점수가 가장 높은 상위 5개 매물 조회
        Set<String> topPropertyIds = redisTemplate.opsForZSet().reverseRange(RANKING_KEY, 0, 4);

        if (topPropertyIds == null || topPropertyIds.isEmpty()) {
            return PropertyResponseDTO.PropertySearchResultList.builder()
                    .totalCount(0)
                    .properties(List.of())
                    .build();
        }

        List<Long> ids = topPropertyIds.stream()
                .map(id -> Long.valueOf(id))
                .toList();

        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchPropertiesByIds(ids);

        return PropertyResponseDTO.PropertySearchResultList.builder()
                .totalCount(properties.size())
                .properties(properties)
                .build();
    }
}
