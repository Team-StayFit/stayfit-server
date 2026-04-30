package com.stayfit.server.batch.writer;

import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.domain.property.repository.PropertyTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class AptRentItemWriter implements ItemWriter<PropertyTransaction> {

    private final PropertyTransactionRepository transactionRepository;


    @Override
    public void write(Chunk<? extends PropertyTransaction> chunk) throws Exception {
        log.info("{} 건의 전월세 거래 데이터 저장 중...", chunk.getItems().size());
        transactionRepository.saveAll(chunk.getItems());
    }
}
