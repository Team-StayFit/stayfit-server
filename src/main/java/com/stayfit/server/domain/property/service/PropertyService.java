package com.stayfit.server.domain.property.service;

import com.fasterxml.jackson.databind.ObjectMapper;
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

    // record 타입의 jackson 역질렬화 문제 이슈
//    @Cacheable(value = "propertySearch", key = "#condition")
//    @Transactional(readOnly = true)
//    public PropertyResponseDTO.PropertySearchResultList searchProperties(PropertyReqDTO.PropertySearchCondition condition) {
//        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchProperties(condition);
//
//        // 레디스 추가: 검색된 매물들의 인기 점수 실시간 누적(캐시 miss시에만 가동)
//        if (properties != null && !properties.isEmpty()) {
//            for (PropertyResponseDTO.PropertyInfo property : properties) {
//                String propertyId = String.valueOf(property.propertyId());
//
//                redisTemplate.opsForZSet().incrementScore(RANKING_KEY, propertyId, 1.0);
//            }
//            redisTemplate.expire(RANKING_KEY, Duration.ofDays(7));
//        }
//
//        return PropertyResponseDTO.PropertySearchResultList.builder()
//                .totalCount(properties.size())
//                .properties(properties)
//                .build();
//    }

    @Transactional(readOnly = true)
    public PropertyResponseDTO.PropertySearchResultList searchProperties(PropertyReqDTO.PropertySearchCondition condition) {
        // 1. 레디스용 키 문자열 생성
        String cacheKey = "propertySearch::"
                + condition.sggName() + "_"
                + condition.umdName() + "_"
                + condition.transactionType() + "_"
                + condition.maxPrice() + "_"
                + condition.infraCategories();

        try {
            // 2. 캐시 조회
            String cachedJson = redisTemplate.opsForValue().get(cacheKey);
            if (cachedJson != null) {
                // 캐시 히트 후 DTO 레코드로 복원
                ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                return objectMapper.readValue(cachedJson, PropertyResponseDTO.PropertySearchResultList.class);
            }
        } catch (Exception e) {
            // 캐시 읽기 실패 시 로그를 남긴 뒤 DB 조회로 우회
            System.out.println("캐시 읽기 실패: " + e.getMessage());
        }

        // 3. 캐시 미스 시 DB 호출
        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchProperties(condition);

        // 인기 점수 실시간 누적
        if (properties != null && !properties.isEmpty()) {
            for (PropertyResponseDTO.PropertyInfo property : properties) {
                String propertyId = String.valueOf(property.propertyId());
                redisTemplate.opsForZSet().incrementScore(RANKING_KEY, propertyId, 1.0);
            }
            redisTemplate.expire(RANKING_KEY, Duration.ofDays(7));
        }

        PropertyResponseDTO.PropertySearchResultList result = PropertyResponseDTO.PropertySearchResultList.builder()
                .totalCount(properties != null ? properties.size() : 0)
                .properties(properties != null ? properties : List.of())
                .build();

        try {
            // 4. 결과를 JSON 문자열로 만들어 레디스에 5분간 저장
            ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
            String jsonString = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(cacheKey, jsonString, 5, java.util.concurrent.TimeUnit.MINUTES);
        } catch (Exception e) {
            System.out.println("캐시 저장 실패: " + e.getMessage());
        }

        return result;
    }

//    @Cacheable(value = "top5Properties", key="'ranking'")
//    @Transactional(readOnly = true)
//    public PropertyResponseDTO.PropertySearchResultList getTop5Properties() {
//        // 레디스 sorted set에서 점수가 가장 높은 상위 5개 매물 조회
//        Set<String> topPropertyIds = redisTemplate.opsForZSet().reverseRange(RANKING_KEY, 0, 4);
//
//        if (topPropertyIds == null || topPropertyIds.isEmpty()) {
//            return PropertyResponseDTO.PropertySearchResultList.builder()
//                    .totalCount(0)
//                    .properties(List.of())
//                    .build();
//        }
//
//        List<Long> ids = topPropertyIds.stream()
//                .map(id -> Long.valueOf(id))
//                .toList();
//
//        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchPropertiesByIds(ids);
//
//        return PropertyResponseDTO.PropertySearchResultList.builder()
//                .totalCount(properties.size())
//                .properties(properties)
//                .build();
//    }

    @Transactional(readOnly = true)
    public PropertyResponseDTO.PropertySearchResultList getTop5Properties() {
        // 1. 랭킹 캐시 전용 키 선언
        String cacheKey = "top5Properties::ranking";
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        try {
            // 2. 랭킹 캐시 먼저 조회
            String cachedJson = redisTemplate.opsForValue().get(cacheKey);
            if (cachedJson != null) {
                // 캐시 히트 시 안전하게 DTO 레코드로 역직렬화 반환
                return objectMapper.readValue(cachedJson, PropertyResponseDTO.PropertySearchResultList.class);
            }
        } catch (Exception e) {
            System.out.println("랭킹 캐시 읽기 실패: " + e.getMessage());
        }

        // 3. 캐시 미스 시 실시간 ZSet 명부에서 탑 5 뽑아오기
        Set<String> topPropertyIds = redisTemplate.opsForZSet().reverseRange(RANKING_KEY, 0, 4);

        if (topPropertyIds == null || topPropertyIds.isEmpty()) {
            return PropertyResponseDTO.PropertySearchResultList.builder()
                    .totalCount(0)
                    .properties(List.of())
                    .build();
        }

        List<Long> ids = topPropertyIds.stream()
                .map(Long::valueOf)
                .toList();

        // 4. DB에서 실제 매물 정보 긁어오기
        List<PropertyResponseDTO.PropertyInfo> properties = propertyRepository.searchPropertiesByIds(ids);

        PropertyResponseDTO.PropertySearchResultList result = PropertyResponseDTO.PropertySearchResultList.builder()
                .totalCount(properties.size())
                .properties(properties)
                .build();

        try {
            // 5. 랭킹 결과를 JSON 문자열로 담아 3분간 캐싱 저장
            String jsonString = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(cacheKey, jsonString, 3, java.util.concurrent.TimeUnit.MINUTES);
        } catch (Exception e) {
            System.out.println("랭킹 캐시 저장 실패: " + e.getMessage());
        }

        return result;
    }
}
