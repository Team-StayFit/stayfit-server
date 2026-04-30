package com.stayfit.server.batch.job;

import com.stayfit.server.batch.partitioner.AddressCodePartitioner;
import com.stayfit.server.batch.processor.AptRentItemProcessor;
import com.stayfit.server.batch.reader.AptRentItemReader;
import com.stayfit.server.batch.writer.AptRentItemWriter;
import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.infrastructure.openapi.dto.apt_rent.AptRentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AptRentBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final AddressCodePartitioner partitioner;

    @Bean
    public Job importAptRentJob() {
        return new JobBuilder("importAptRentJob", jobRepository)
                .start(rentManagerStep()) // 전월세 전용 매니저 스텝
                .build();
    }

    // 1. 파티션을 총괄하는 매니저 스텝
    @Bean
    public Step rentManagerStep() {
        return new StepBuilder("rentManagerStep", jobRepository)
                .partitioner("importAptRentStep", partitioner) // 매매와 동일한 파티셔너 사용
                .step(importAptRentStep(null, null, null))
                .gridSize(3) // API 할당량 고려하여 3개 정도가 적당합니다
                .taskExecutor(rentTaskExecutor())
                .build();
    }

    @Bean
    public TaskExecutor rentTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("rent-batch-"); // 쓰레드 이름으로 구분 가능
        executor.initialize();
        return executor;
    }

    // 2. 실제 전월세 데이터를 처리하는 작업 스텝
    @Bean
    public Step importAptRentStep(
            AptRentItemReader reader,
            AptRentItemProcessor processor,
            AptRentItemWriter writer
    ) {
        return new StepBuilder("importAptRentStep", jobRepository)
                .<AptRentResponse.Item, PropertyTransaction> chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .allowStartIfComplete(true)
                .transactionManager(transactionManager)
                .listener(new StepExecutionListener() {
                    @Override
                    public ExitStatus afterStep(StepExecution stepExecution) {
                        // 매매 때와 동일하게 예외가 없으면 성공 처리 보장
                        if (stepExecution.getFailureExceptions().isEmpty()) {
                            stepExecution.setStatus(BatchStatus.COMPLETED);
                            stepExecution.setExitStatus(ExitStatus.COMPLETED);
                            return ExitStatus.COMPLETED;
                        }
                        return null;
                    }
                })
                .build();
    }
}
