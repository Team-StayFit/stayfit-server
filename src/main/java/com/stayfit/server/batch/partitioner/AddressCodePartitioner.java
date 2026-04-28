package com.stayfit.server.batch.partitioner;

import com.stayfit.server.domain.property.repository.AddressCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AddressCodePartitioner implements Partitioner {

    private final AddressCodeRepository addressCodeRepository;


    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        List<String> sggCodes = addressCodeRepository.findDistinctSggCodes();

        Map<String, ExecutionContext> result = new HashMap<>();

        for (String sggCode : sggCodes) {
            ExecutionContext context = new ExecutionContext();
            context.putString("sggCd", sggCode); // 각 Step이 실행될 때 사용할 파라미터
            result.put("partition_" + sggCode, context);
        }

        return result;
    }
}
