package kr.rsss.parking.iam.domain.global.result.exception;

import kr.rsss.parking.iam.domain.global.commons.lang.map.DataMap;
import kr.rsss.parking.iam.domain.global.commons.logging.ErrorLogger;
import kr.rsss.parking.iam.domain.global.result.EndResult;
import kr.rsss.parking.iam.domain.global.result.Result;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * `ResultException` 클래스는 `Result` 인터페이스를 구현하며, 작업 또는 네트워크 요청 중 발생한 예외를 표현하기 위해 사용된다.
 * <p>
 * 이 클래스는 예외 발생 시 추가적인 정보를 제공하기 위해 결과 코드(`code`), 데이터 맵(`data`), 그리고 에러 레벨(`level`)을 포함한다. 이를 통해
 * 애플리케이션은 예외 상황에서 더욱 세부적인 정보를 처리하거나 기록 관리할 수 있다.
 * <p>
 * 이 클래스는 `RuntimeException`을 확장하여 비검사 예외(unchecked exception)를 나타내며, 런타임 시 예외 상황을 처리하기 위해 사용된다.
 * <p>
 * {@link Result} 인터페이스와의 통합으로 인해 애플리케이션 레이어 전반에 걸쳐 일관된 방식으로 결과와 예외를 관리할 수 있도록 한다.
 */
@Getter
public final class ResultException extends RuntimeException implements Result {

    /**
     * 예외와 관련된 결과 코드를 나타냄.
     */
    private final int code;

    /**
     * 예외와 관련된 추가 데이터를 저장하기 위한 데이터 맵.
     */
    @Getter(AccessLevel.NONE)
    private final DataMap data = new DataMap();

    /**
     * 예외의 심각도를 나타내는 로깅 레벨을 저장하는 변수.
     * <p>
     * 이 필드는 로그 기록 또는 예외 처리 시 예외의 중요도를 기반으로 적절한 작업을 수행하기 위해 사용된다.
     */
    private final ErrorLogger.Level level;

    /**
     * ResultException 생성자는 주어진 EndResult 객체를 기반으로 예외를 생성한다.
     *
     * @param result 예외 생성에 필요한 정보를 포함하는 EndResult 객체. 메시지, 결과 코드, 오류 심각도 레벨과 같은 정보를 제공하며, null이 될 수
     *               없다.
     */
    public ResultException(@NonNull final EndResult result) {
        super(result.getMessage());
        this.code = result.getCode();
        this.level = result.getLevel();
    }

    /**
     * ResultException 생성자는 주어진 EndResult 객체와 Throwable 객체를 기반으로 예외를 생성한다.
     *
     * @param result 예외 생성에 필요한 정보를 포함하는 EndResult 객체. 메시지, 결과 코드, 오류 심각도 레벨과 같은 정보를 제공하며, null이 될 수
     *               없다.
     * @param cause  예외가 발생한 원인을 나타내는 Throwable 객체. null이 될 수 없다.
     */
    public ResultException(@NonNull final EndResult result, @NonNull final Throwable cause) {
        super(result.getMessage(), cause);
        this.code = result.getCode();
        this.level = result.getLevel();
    }

    /**
     * ResultException 생성자는 주어진 EndResult 객체와 Throwable 객체를 기반으로 예외를 생성한다.
     *
     * @param result 예외 생성에 필요한 정보를 포함하는 EndResult 객체. 메시지, 결과 코드, 오류 심각도 레벨과 같은 정보를 제공하며, null이 될 수
     *               없다.
     * @param additionalMessage 예외가 발생한 원인에 대한 추가적인 메세지. null이 될 수 없다.
     */
    public ResultException(@NonNull final EndResult result, @NonNull final String additionalMessage) {
        super(result.getMessage());
        this.code = result.getCode();
        this.level = result.getLevel();

        HashMap<String, String> failures = new HashMap<>();
        failures.put("message", additionalMessage);
        addData("failures", failures);
    }

    @NonNull
    @Override
    public String getMessage() {
        return super.getMessage();
    }

    public Map<String, Object> getData() {
        return Collections.unmodifiableMap(data);
    }

    /**
     * 데이터 맵에 새로운 데이터를 추가한다.
     *
     * @param name 데이터를 식별하기 위한 키 값. null이 될 수 없다.
     * @param val  추가하려는 데이터 값. null이 될 수 있다.
     */
    public void addData(@NonNull final String name, final Object val) {
        data.put(name, val);
    }

    /**
     * 데이터 맵에 여러 데이터를 추가한다.
     *
     * @param values 추가할 데이터의 키-값 쌍을 포함하는 Map 객체. 키는 문자열로, 값은 Object 타입이며, null 값은 허용되지 않는다.
     */
    public void addData(@NonNull final Map<String, Object> values) {
        data.putAll(values);
    }
}

