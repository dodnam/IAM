package kr.rsss.parking.iam.domain.apiAccessLog.service;

import kr.rsss.parking.iam.domain.apiAccessLog.entity.ApiAccessLogEntity;
import kr.rsss.parking.iam.domain.apiAccessLog.repository.ApiAccessLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiAccessLogService {
    private final ApiAccessLogRepository repository;

    @Async
    public void saveAsync(ApiAccessLogEntity log) {
        repository.save(log);
    }
}
