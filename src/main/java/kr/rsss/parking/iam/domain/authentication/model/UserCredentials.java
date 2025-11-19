package kr.rsss.parking.iam.domain.authentication.model;


import kr.rsss.parking.iam.domain.global.domain.security.PasswordMismatchingCountable;
import kr.rsss.parking.iam.domain.global.domain.utils.Password;
import kr.rsss.parking.iam.domain.global.utils.ChangeAwareEntity;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.time.LocalDateTime;

/**
 * 비밃번호
 */
@Builder
@EqualsAndHashCode(callSuper = false)
@Getter
public class UserCredentials extends ChangeAwareEntity implements PasswordMismatchingCountable {

    public static final String UID_PREFIX = "cdt";

    @NonNull
    private final String uid;

    @NonNull
    private final Integer userId;

    @NonNull
    private final String id;

    @NonNull
    private final String userName;

    @NonNull
    private final String password;

    @NonNull
    private final String salt;

    /**
     * 현재까지 비밀번호가 틀린 횟수. {@link #isNotMismatched(String)}가 true를 반환한다고 자동으로 증가하지 않는다.
     */
    @NonNull
    private int mismatchingCount;

    @NonNull
    private LocalDateTime lastChanged;

    @NonNull
    private Integer permissionId;

    @NonNull
    private String permissionName;

    @NonNull
    private LocalDateTime modified;

    /**
     * 주어진 평문 비밀번호가 저장된 암호화된 비밀번호와 일치하지 않는지를 확인한다.
     *
     * @param plainPassword 검증할 평문 비밀번호
     * @return 비밀번호가 비어 있거나, 저장된 암호화된 비밀번호와 일치하지 않을 경우 true를 반환하며, 그렇지 않으면 false를 반환한다. 암호화 과정에서 예외가
     * 발생할 경우 true를 반환한다.
     */
    public boolean isNotMismatched(final String plainPassword) {
        return Password.isNotMismatched(plainPassword, password, salt);
    }

    public boolean isMatched(final String plainPassword) {
        return Password.isMatched(plainPassword, password);
    }

    public void increaseMismatchingCount() {
        mismatchingCount = registerChange("mismatchingCount", mismatchingCount + 1,
                mismatchingCount);
    }

    public void resetMismatchingCount() {
        mismatchingCount = registerChange("mismatchingCount", 0, mismatchingCount);
        lastChanged = registerChange("lastChange", LocalDateTime.now(), lastChanged);
    }
}
