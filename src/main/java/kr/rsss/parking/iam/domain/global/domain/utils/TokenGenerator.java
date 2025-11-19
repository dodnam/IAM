package kr.rsss.parking.iam.domain.global.domain.utils;

import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 토큰 생성기
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TokenGenerator {

    private static final int UID_LENGTH = 32;
    private static final int SALT_LENGTH = 8;
    private static final int ACCESS_TOKEN_TAIL_LENGTH = 18;
    private static final int TFA_CODE_LENGTH = 6;

    /**
     * 고유 식별자를 생성한다.
     * <p>
     * 생성된 식별자는 주어진 접두사와 생성 시점 기반의 타임스탬프가 결합된 문자열이며, 남는 길이를 소문자와 숫자로 구성된 랜덤 값으로 채운다.
     *
     * @param prefix  접두사 문자열. {@code null} 또는 빈 문자열이면 접두사를 생략한다.
     * @param created 생성 시점. {@code null}인 경우 현재 시간을 사용한다.
     * @return 생성된 고유 식별자 문자열
     */
    public static String uid(final String prefix, final LocalDateTime created) {
        String timestamp = created == null ? U.timestamp() : U.timestamp(created);
        String fixed = (U.isNotBlank(prefix) ? prefix + "-" : "") + timestamp;
        int subLength = Math.max(0, UID_LENGTH - fixed.length() - 1);
        return fixed + "-" + U.token(U.TOKEN_STRAP_LOWER_NUMERIC, subLength);
    }

    /**
     * SHA-256 암호화에 사용되는 임의의 SALT 값을 생성한다.
     * <p>
     * SALT 값은 {@link #SALT_LENGTH} 길이의 영문자 및 숫자로 구성된 문자열이다.
     *
     * @return 생성된 SALT 문자열
     */
    public static String salt() {
        return U.token(SALT_LENGTH);
    }

    /**
     * 액세스 토큰을 생성한다.
     * <p>
     * <code>{yyyyMMddHHmmss}{영대소문자/숫자}</code>형식의 32자리 문자열이다.
     *
     * @return 생성된 액세스 토큰 문자열
     */
    public static String accessToken() {
        return U.timestamp() + U.token(U.TOKEN_STRAP_FULL, ACCESS_TOKEN_TAIL_LENGTH);
    }

    /**
     * 2단계 인증(Two-Factor Authentication)에 사용되는 인증 코드를 생성한다.
     * <p>
     * 생성된 코드는 {@link #TFA_CODE_LENGTH} 길이의 숫자로 구성된 문자열이다.
     *
     * @return 생성된 2단계 인증 코드
     */
    public static String tfaCode() {
        return U.token(TFA_CODE_LENGTH);
    }
}