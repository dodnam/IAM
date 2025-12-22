package kr.rsss.parking.iam.domain.apiAccessLog.repository;

import kr.rsss.parking.iam.domain.apiAccessLog.entity.ApiAccessLogEntity;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.jooq.generated.iam.tables.ApiAccessLog;
import kr.rsss.parking.iam.jooq.generated.iam.tables.records.ApiAccessLogRecord;
import kr.rsss.parking.iam.jooq.generated.iam.tables.records.UserRecord;
import org.jooq.DSLContext;
import org.jooq.Table;
import org.jooq.impl.DAOImpl;
import org.springframework.stereotype.Component;

@Component
public class ApiAccessLogRepositoryImpl extends DAOImpl<ApiAccessLogRecord, ApiAccessLogEntity, String> implements ApiAccessLogRepository {

    private static final ApiAccessLog aal = ApiAccessLog.API_ACCESS_LOG;
    private final DSLContext dsl;

    protected ApiAccessLogRepositoryImpl(DSLContext dsl) {
        super(ApiAccessLog.API_ACCESS_LOG, ApiAccessLogEntity.class, dsl.configuration());
        this.dsl = dsl;
    }

    @Override
    public void save(ApiAccessLogEntity log) {
        insert(log);
    }

    @Override
    public String getId(ApiAccessLogEntity apiAccessLogEntity) {
        return apiAccessLogEntity.getId();
    }
}
