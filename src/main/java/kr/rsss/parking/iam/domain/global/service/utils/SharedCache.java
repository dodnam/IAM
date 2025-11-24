package kr.rsss.parking.iam.domain.global.service.utils;

import jakarta.annotation.Nullable;
import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import kr.rsss.parking.iam.domain.authentication.setting.repository.AppSettingRepository;
import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@code SharedCache}는 애플리케이션 전역에서 사용할 수 있는 캐싱 기능을 제공하는 클래스이다.
 *
 * <p>이 클래스는 설정 데이터 및 임의의 데이터를 캐싱하여 성능을 향상시키고 데이터베이스 접근을 최소화한다.
 * 설정 데이터는 {@link AppSettingEntity.Code}를 기반으로 캐시되며, 임의의 데이터는 {@link SharedCache.GenericKey}를 기반으로 캐시된다.
 *
 * <p>동일한 코드나 키에 대해 이미 캐시된 데이터가 있을 경우, 기존 값을 반환하며, 캐시된 데이터가 없을 경우
 * 데이터베이스나 외부 소스로부터 데이터를 로드하여 캐시에 저장한다.
 *
 * <p>이 클래스는 멀티스레드 환경에서 안전하게 작동하도록 설계되었으며, 내부적으로 {@link ConcurrentHashMap}을 사용하여
 * 캐싱 데이터를 처리한다.
 */
@Component
@RequiredArgsConstructor
public class SharedCache {

    private final AppSettingRepository appSettingRepository;

    private final Map<AppSettingEntity.Code, String> settingCache = new ConcurrentHashMap<>();
    private final Map<GenericKey, Object> genericCache = new ConcurrentHashMap<>();

    @Nullable
    public String loadSetting(@NonNull AppSettingEntity.Code code, String defaultValue) {
        return settingCache.computeIfAbsent(code, c -> {
            String value = appSettingRepository.findValueByCode(c);
            return U.isBlank(value) ? defaultValue : value;
        });
    }

    public int loadSettingInt(@NonNull AppSettingEntity.Code code, int defaultValue) {
        return U.parseInt(loadSetting(code, null), defaultValue);
    }

    @Nullable
    public Object loadGeneric(@NonNull GenericKey key, Object defaultValue) {
        return genericCache.getOrDefault(key, defaultValue);
    }

    public void storeGeneric(@NonNull GenericKey key, Object value) {
        genericCache.put(key, value);
    }

    public void removeSetting(@NonNull AppSettingEntity.Code code) {
        settingCache.remove(code);
    }

    public void removeGeneric(@NonNull GenericKey key) {
        genericCache.remove(key);
    }

    public synchronized void clearSettingCache() {
        settingCache.clear();
    }

    public synchronized void clearGenericCache() {
        genericCache.clear();
    }

    /**
     * {@code GenericKey}는 {@link SharedCache} 클래스에서 임의의 데이터를 식별하기 위해 사용되는 열거형 클래스이다. 이 키는
     * {@code SharedCache}의 제네릭 데이터 캐시에 접근하거나 데이터를 저장 및 제거할 때 사용된다.
     * <p>
     * 코딩 중 어떤 값을 {@code SharedCache} 객체에 저장해서 사용하려면, 그 키를 열거자에 추가로 정의해 사용한다.
     */
    public enum GenericKey {

    }
}
