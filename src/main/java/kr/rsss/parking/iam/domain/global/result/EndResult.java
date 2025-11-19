package kr.rsss.parking.iam.domain.global.result;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.commons.logging.ErrorLogger;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * {@link Result} 인터페이스를 구현 불변 객체
 */
@SuppressWarnings("ClassCanBeRecord")
@RequiredArgsConstructor
@EqualsAndHashCode
@Getter
public final class EndResult implements Result {

    private final int code;

    @NonNull
    private final String message;

    /**
     * 작업 결과에서 오류의 심각도를 나타내는 로깅 레벨을 정의하는 변수.
     */
    @NonNull
    private final ErrorLogger.Level level;

    @Override
    public String toString() {
        return U.toFullJson(this);
    }
}
