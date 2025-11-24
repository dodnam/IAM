package kr.rsss.parking.iam.domain.authentication.setting.model;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import lombok.*;

/**
 * 애플리케이션 세팅
 */
@Builder
@EqualsAndHashCode
@Getter
public class AppSettingEntity {

    @NonNull
    private final Code code;

    private final String value;

    @NonNull
    private final String description;

    @NonNull
    private final ActionTag creation;

    @NonNull
    private final ActionTag modification;

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

    @RequiredArgsConstructor
    @Getter
    public enum Code {
        ARIA_KEY("현재 암호화/복호화 키"),
        ARIA_KEY_PREV("직전 암호화/복호화 키"),
        MAX_PASSWORD_MATCHING_TRY_COUNT("비밀번호 실패 허용 횟수"), // 0보다 커야 유효함
        LAST_LOGIN_TRY_MINUTES("로그인 시도 금지 만료 시간"), // 0보다 커야 유효함
        USER_ACCESS_TIMEOUT_IN_MINUTES("비접속 사용자 접근 만료 시간(분)"),
        ;
        private final String description;
    }

    public static AppSettingEntity create(Code code, String value, ActionTag creation) {
        return AppSettingEntity.builder()
                .code(code)
                .value(value)
                .description(code.getDescription())
                .creation(creation)
                .modification(creation)
                .build();
    }
}