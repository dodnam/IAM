package kr.rsss.parking.iam.domain.apiAccessLog.repository;


import kr.rsss.parking.iam.domain.apiAccessLog.entity.ApiAccessLogEntity;

public interface ApiAccessLogRepository {
    void save(ApiAccessLogEntity log);
}
