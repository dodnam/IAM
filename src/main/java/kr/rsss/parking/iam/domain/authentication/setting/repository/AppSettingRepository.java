package kr.rsss.parking.iam.domain.authentication.setting.repository;

import kr.rsss.parking.iam.domain.authentication.setting.demand.AppSettingUpdateDemand;
import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import lombok.NonNull;

public interface AppSettingRepository {

    String findValueByCode(@NonNull AppSettingEntity.Code code);
    AppSettingEntity findAppSettingByCode(@NonNull AppSettingEntity.Code code);

    AppSettingEntity saveAppSetting(AppSettingEntity entity);

    void updateValue(AppSettingEntity.Code code, AppSettingUpdateDemand demand);
}

