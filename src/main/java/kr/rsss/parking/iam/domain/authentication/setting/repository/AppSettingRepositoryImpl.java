package kr.rsss.parking.iam.domain.authentication.setting.repository;

import kr.rsss.parking.iam.domain.authentication.setting.demand.AppSettingUpdateDemand;
import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import kr.rsss.parking.iam.jooq.generated.iam.tables.AppSetting;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AppSettingRepositoryImpl implements AppSettingRepository{
    private static final AppSetting s = AppSetting.APP_SETTING;

    private final DSLContext dsl;
    @Override
    public String findValueByCode(AppSettingEntity.@NonNull Code code) {
        return dsl.select(s.VALUE)
                .from(s)
                .where(s.CODE.eq(code.name()))
                .fetchOptional(s.VALUE)
                .orElse(null);
    }

    @Override
    public AppSettingEntity findAppSettingByCode(AppSettingEntity.@NonNull Code code) {
        return null;
    }

    @Override
    public AppSettingEntity saveAppSetting(AppSettingEntity entity) {
        return null;
    }

    @Override
    public void updateValue(AppSettingEntity.Code code, AppSettingUpdateDemand demand) {

    }
}
