package com.stayfit.server.domain.property.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.stayfit.server.domain.property.dto.PropertyReqDTO;
import com.stayfit.server.domain.property.dto.PropertyResponseDTO;
import com.stayfit.server.domain.property.enums.InfraCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.stayfit.server.domain.property.entity.QProperty.property;
import static com.stayfit.server.domain.property.entity.QAddressCode.addressCode;
import static com.stayfit.server.domain.property.entity.QPropertyDetail.propertyDetail;
import static com.stayfit.server.domain.property.entity.QPropertyTransaction.propertyTransaction;
import static com.stayfit.server.domain.property.entity.QPropertyInfrastructure.propertyInfrastructure;

// GroupBy 관련 static import
import static com.querydsl.core.group.GroupBy.groupBy;
import static com.querydsl.core.group.GroupBy.list;

@Repository
@RequiredArgsConstructor
public class PropertyRepositoryImpl implements PropertyRepositoryCustom{

    private final JPAQueryFactory queryFactory;


    @Override
    public List<PropertyResponseDTO.PropertyInfo> searchProperties(PropertyReqDTO.PropertySearchCondition condition) {
        return queryFactory
                .from(property)
                .join(property.addressCode, addressCode)
                .leftJoin(property.propertyTransactions, propertyTransaction)
                .leftJoin(property.propertyDetail, propertyDetail)
                .leftJoin(property.propertyInfrastructures, propertyInfrastructure)
                .where(
                        // 1. 주소 조건
                        addressCode.sggName.eq(condition.sggName()),
                        eqUmdName(condition.umdName()),

                        // 2. 거래 조건
                        eqTransactionType(condition.transactionType()),
                        lteMaxPrice(condition.maxPrice()),
                        lteMaxMonthlyRent(condition.maxMonthlyRent()),
                        aroundExclusiveArea(condition.exclusiveArea()),

                        // 3. 상세 정보 조건
                        eqConstructor(condition.constructor()),
                        goeMinParkingRatio(condition.minParkingRatio()),

                        // 4. 인프라 필터링(서브쿼리 방식)
                        containsInfraCategories(condition.infraCategories())
                )
                // 조회된 결과 prop.id 기준 dto로 바로 매핑(쿼리 최적화)
                .transform(
                        groupBy(property.id).list(
                                Projections.constructor(PropertyResponseDTO.PropertyInfo.class,
                                        property.id,
                                        property.name,
                                        property.roadAddress,
                                        propertyTransaction.type.stringValue(),
                                        propertyTransaction.price,
                                        propertyTransaction.monthlyRent,
                                        propertyTransaction.exclusiveArea,
                                        propertyDetail.constructor,
                                        propertyDetail.parkingAbove.add(propertyDetail.parkingUnder)
                                                .doubleValue().divide(propertyDetail.totalHouseHolds.nullif(0)),
                                        list(Projections.constructor(PropertyResponseDTO.InfraDetail.class,
                                                propertyInfrastructure.category,
                                                propertyInfrastructure.placeName,
                                                propertyInfrastructure.distance
                                        ).skipNulls())
                                )
                        )
                );
    }


    // --- 동적 쿼리를 위한 BooleanExpression 메서드들 ---

    private BooleanExpression eqUmdName(String umdName) {
        return umdName != null ? addressCode.umdName.eq(umdName) : null;
    }

    private BooleanExpression eqTransactionType(String type) {
        return type != null ? propertyTransaction.type.stringValue().eq(type) : null;
    }

    private BooleanExpression lteMaxPrice(Long maxPrice) {
        return maxPrice != null ? propertyTransaction.price.loe(maxPrice) : null;
    }

    private BooleanExpression lteMaxMonthlyRent(Long rent) {
        return rent != null ? propertyTransaction.monthlyRent.loe(rent) : null;
    }

    private BooleanExpression eqConstructor(String constructor) {
        return constructor != null ? propertyDetail.constructor.eq(constructor) : null;
    }

    private BooleanExpression goeMinParkingRatio(Double minRatio) {
        if (minRatio == null) return null;
        return propertyDetail.parkingAbove.add(propertyDetail.parkingUnder)
                .doubleValue().divide(propertyDetail.totalHouseHolds.nullif(0))
                .goe(minRatio);
    }

    /**
     * 전용면적 동적 검색
     * - 1순위: 실거래가 기반 정확한 면적 (±3.0 오차 허용)
     * - 2순위: 실거래가가 없을 경우, propertyDetail 기반 범위별 세대수로 Fallback
     */
    private BooleanExpression aroundExclusiveArea(Double targetArea) {
        if (targetArea == null) return null;

        // 1. Transaction 데이터 매칭 (마진 ±3.0 적용)
        double margin = 3.0;
        BooleanExpression exactMatch = propertyTransaction.exclusiveArea.between(
                targetArea - margin, targetArea + margin
        );

        // 2. PropertyDetail 데이터 매칭 (구간별 세대수가 0보다 큰지 확인)
        BooleanExpression rangeMatch;
        if (targetArea <= 60.0) {
            rangeMatch = propertyDetail.area60Count.gt(0);
        } else if (targetArea <= 85.0) {
            rangeMatch = propertyDetail.area85Count.gt(0);
        } else if (targetArea <= 135.0) {
            rangeMatch = propertyDetail.area135Count.gt(0);
        } else {
            rangeMatch = propertyDetail.areaOver135Count.gt(0);
        }

        // 3. 결론: 거래 조건이 맞거나 OR (거래 데이터가 없고 & 상세정보가 존재하며 & 해당 면적 구간 세대수가 있는 경우)
        return exactMatch.or(
                propertyTransaction.id.isNull()
                        .and(propertyDetail.isNotNull())
                        .and(rangeMatch)
        );
    }

    private BooleanExpression containsInfraCategories(List<InfraCategory> categories) {
        if (categories == null || categories.isEmpty()) return null;

        return property.id.in(
                JPAExpressions.select(propertyInfrastructure.property.id)
                        .from(propertyInfrastructure)
                        .where(propertyInfrastructure.category.in(categories))
        );
    }

    // 랭킹 조회용 메서드
    @Override
    public List<PropertyResponseDTO.PropertyInfo> searchPropertiesByIds(List<Long> ids) {
        return queryFactory
                .from(property)
                // 기존 조인 구조는 100% 동일하게 가져갑니다 (DTO 채워야 하니까요)
                .join(property.addressCode, addressCode)
                .leftJoin(property.propertyTransactions, propertyTransaction)
                .leftJoin(property.propertyDetail, propertyDetail)
                .leftJoin(property.propertyInfrastructures, propertyInfrastructure)
                .where(
                        property.id.in(ids)
                )
                .transform(
                        groupBy(property.id).list(
                                Projections.constructor(PropertyResponseDTO.PropertyInfo.class,
                                        property.id,
                                        property.name,
                                        property.roadAddress,
                                        propertyTransaction.type.stringValue(),
                                        propertyTransaction.price,
                                        propertyTransaction.monthlyRent,
                                        propertyTransaction.exclusiveArea,
                                        propertyDetail.constructor,
                                        propertyDetail.parkingAbove.add(propertyDetail.parkingUnder)
                                                .doubleValue().divide(propertyDetail.totalHouseHolds.nullif(0)),
                                        list(Projections.constructor(PropertyResponseDTO.InfraDetail.class,
                                                propertyInfrastructure.category,
                                                propertyInfrastructure.placeName,
                                                propertyInfrastructure.distance
                                        ).skipNulls())
                                )
                        )
                );
    }
}
