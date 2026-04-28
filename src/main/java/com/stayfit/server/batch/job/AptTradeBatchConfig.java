package com.stayfit.server.batch.job;

import com.stayfit.server.batch.partitioner.AddressCodePartitioner;
import com.stayfit.server.batch.processor.AptTradeItemProcessor;
import com.stayfit.server.batch.reader.AptTradeApiItemReader;
import com.stayfit.server.batch.writer.AptTradeItemWriter;
import com.stayfit.server.domain.property.entity.PropertyTransaction;
import com.stayfit.server.infrastructure.openapi.dto.apt_trade.AptTradeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AptTradeBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    //private final AptTradeApiItemReader reader;
    //private final AptTradeItemProcessor processor;
    //private final AptTradeItemWriter writer;
    private final AddressCodePartitioner partitioner;

    @Bean
    public Job importAptTradeJob() {
        return new JobBuilder("importAptTradeJob", jobRepository)
                .start(managerStep()) // 바로 Step으로 안 가고 managerStep으로!
                .build();
    }

    // 1. 파티션을 총괄하는 매니저 스텝
    @Bean
    public Step managerStep() {
        return new StepBuilder("managerStep", jobRepository)
                .partitioner("importAptTradeStep", partitioner) // 아까 만든 파티셔너
                .step(importAptTradeStep(null, null, null)) // 실제 작업할 스텝
                .gridSize(3) // 한 번에 실행할 병렬 쓰레드 수 (API 제한 봐서 조절하세요)
                .taskExecutor(taskExecutor())
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // 기본 5개 쓰레드 유지
        executor.setMaxPoolSize(10);   // 최대 10개까지 확장
        executor.setQueueCapacity(25); // 대기열
        executor.setThreadNamePrefix("apt-batch-");
        executor.initialize();
        return executor;
    }

    // 2. 실제 데이터를 긁어오는 작업 스텝
    @Bean
    public Step importAptTradeStep(
            AptTradeApiItemReader reader,   // @StepScope 빈이 주입됨
            AptTradeItemProcessor processor,
            AptTradeItemWriter writer
    ) {
        return new StepBuilder("importAptTradeStep", jobRepository)
                .<AptTradeResponse.Item, PropertyTransaction> chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .allowStartIfComplete(true)
                .transactionManager(transactionManager)
                .listener(new StepExecutionListener() {
                    @Override
                    public ExitStatus afterStep(StepExecution stepExecution) {
                        // 만약 예외가 없는데 실패로 뜨는 거라면 강제로 성공 처리
                        if (stepExecution.getFailureExceptions().isEmpty()) {
                            stepExecution.setStatus(BatchStatus.COMPLETED); // 배치 상태 강제 변경
                            stepExecution.setExitStatus(ExitStatus.COMPLETED); // 종료 코드 강제 변경
                            return ExitStatus.COMPLETED;
                        }
                        return null; // 진짜 에러가 있을 땐 건드리지 않음
                    }
                })
                .build();
    }

    @Bean(name = "asyncJobLauncher") // 이름을 다르게 설정
    @Primary
    public JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
        jobLauncher.setJobRepository(jobRepository);
        jobLauncher.setTaskExecutor(new SimpleAsyncTaskExecutor());
        jobLauncher.afterPropertiesSet();
        return jobLauncher;
    }
}
