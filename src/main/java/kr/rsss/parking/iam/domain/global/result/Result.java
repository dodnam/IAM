package kr.rsss.parking.iam.domain.global.result;

import lombok.NonNull;

/**
 * 작업 결과를 코드와 메시지로 표현한 인터페이스
 */
public interface Result {

    /**
     * 결과 코드(result code)를 반환한다.
     * <p>
     * 결과 코드는 6자리 숫자로서, 앞의 세 자리는 HTTP Status를, 뒤의 세 자리는 상세 코드를 의미한다.
     *
     * @return 결과 상태를 나타내는 정수형 코드
     */
    int getCode();

    /**
     * 작업 결과 또는 네트워크 요청과 관련된 메시지를 반환한다.
     *
     * @return 작업 결과를 나타내는 메시지 (null이 아닌 문자열)
     */
    @NonNull
    String getMessage();

    /**
     * HTTP 상태 코드를 반환한다.
     * <p>
     * 이 메서드는 결과 코드(result code)를 기반으로 HTTP 상태 코드를 계산하여 반환한다. 결과 코드를 1000으로 나눈 몫이 HTTP 상태 코드로 해석된다.
     *
     * @return HTTP 상태 코드를 나타내는 정수형 값
     */
    default int getHttpStatus() {
        return getCode() / 1000;
    }

    /**
     * HTTP 상태 코드가 2xx 범위에 해당하는지 확인한다.
     * <p>
     * 2xx 범위의 상태 코드는 요청이 성공적으로 처리되었음을 나타낸다.
     *
     * @return HTTP 상태 코드가 2xx 범위에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isHttpStatus2xx() {
        final int code = getCode();
        return code >= 200000 && code < 300000;
    }

    /**
     * HTTP 상태 코드가 3xx 범위에 해당하는지 확인한다.
     * <p>
     * 3xx 범위의 상태 코드는 리다이렉션을 나타낸다.
     *
     * @return HTTP 상태 코드가 3xx 범위에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isHttpStatus3xx() {
        final int code = getCode();
        return code >= 300000 && code < 400000;
    }

    /**
     * HTTP 상태 코드가 4xx 범위에 해당하는지 확인한다.
     * <p>
     * 4xx 범위의 상태 코드는 클라이언트 오류를 나타낸다.
     *
     * @return HTTP 상태 코드가 4xx 범위에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isHttpStatus4xx() {
        final int code = getCode();
        return code >= 400000 && code < 500000;
    }

    /**
     * HTTP 상태 코드가 5xx 범위에 해당하는지 확인한다.
     * <p>
     * 5xx 범위의 상태 코드는 서버 오류를 나타낸다.
     *
     * @return HTTP 상태 코드가 5xx 범위에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isHttpStatus5xx() {
        final int code = getCode();
        return code >= 500000;
    }

    /**
     * 작업이 성공적으로 완료되었는지 확인한다.
     * <p>
     * 이 메서드는 결과 코드가 200000 이상 400000 미만인 경우 작업이 성공한 것으로 간주한다.
     *
     * @return 결과 코드가 성공 범위(200000 <= code < 400000)에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isSucceeded() {
        final int code = getCode();
        return code >= 200000 && code < 400000;
    }

    /**
     * 작업이 실패했는지 확인한다.
     * <p>
     * 이 메서드는 결과 코드가 200000 미만이거나 400000 이상인 경우 작업이 실패한 것으로 간주한다.
     *
     * @return 결과 코드가 실패 범위(200000 미만 또는 400000 이상)에 해당하면 {@code true}, 그렇지 않으면 {@code false}
     */
    default boolean isFailed() {
        final int code = getCode();
        return code < 200000 || code >= 400000;
    }
}
