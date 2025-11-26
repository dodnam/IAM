package kr.rsss.parking.iam.domain.authentication.setting.repository;

import kr.rsss.parking.iam.domain.authentication.setting.demand.AppSettingUpdateDemand;
import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AppSettingRepositoryImpl implements AppSettingRepository{
    @Override
    public String findValueByCode(AppSettingEntity.@NonNull Code code) {
        return null;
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
