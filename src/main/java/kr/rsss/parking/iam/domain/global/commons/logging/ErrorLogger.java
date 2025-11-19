package kr.rsss.parking.iam.domain.global.commons.logging;

import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.slf4j.Logger;

/**
 * 오류 정보를 캡처하고 로깅하는 기능을 제공하는 불변의 유틸리티 클래스.
 *
 * <p>이 클래스는 특정 예외나 오류 정보를 구조화된 형식으로 저장하고, 지정된 로거(Logger)와
 * 로그 레벨(Level)에 따라 로그를 출력하는 기능을 제공한다. 주로 애플리케이션 디버깅 또는 오류 모니터링에 사용된다.</p>
 *
 * <p>로그 출력은 TRACE, DEBUG, INFO, WARN, ERROR의 다섯 가지 로그 레벨을 지원하며,
 * 각 메시지는 일관된 포맷으로 기록된다.</p>
 *
 * <p>이 객체는 빌더 패턴을 사용하여 생성되며, 예외(Throwable)로부터 직접 생성할 수도 있다.</p>
 *
 * <p>내부적으로 오류의 원인(cause)을 탐색하고 스택 트레이스 정보를 활용하여
 * 오류가 발생한 클래스, 메서드, 라인 번호를 저장한다.</p>
 */
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorLogger {

    private static final String FORMAT = """
			{}
			====================================================================================
			      name : {}
			     cause : {}
			   message : {}
			  location : {}, {} line
			    method : {}
			====================================================================================""";

    private final String name;
    private final String msg;
    private final String causeName;
    private final String causeMsg;
    private final String location;
    private final String method;
    private final int line;

    /**
     * 로그 레벨이 TRACE인 메시지를 지정된 Logger를 사용하여 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     */
    public void trace(Logger logger) {
        logger.trace(FORMAT, name, msg, causeName, causeMsg, location, method, line);
    }

    /**
     * 로그 레벨이 DEBUG인 메시지를 지정된 Logger를 사용하여 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     */
    public void debug(Logger logger) {
        logger.debug(FORMAT, name, msg, causeName, causeMsg, location, method, line);
    }

    /**
     * 로그 레벨이 INFO인 메시지를 지정된 Logger를 사용하여 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     */
    public void info(Logger logger) {
        logger.info(FORMAT, name, msg, causeName, causeMsg, location, method, line);
    }

    /**
     * 로그 레벨이 WARN인 메시지를 지정된 Logger를 사용하여 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     */
    public void warn(Logger logger) {
        logger.warn(FORMAT, name, msg, causeName, causeMsg, location, method, line);
    }

    /**
     * 로그 레벨이 ERROR인 메시지를 지정된 Logger를 사용하여 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     */
    public void error(Logger logger) {
        logger.error(FORMAT, name, msg, causeName, causeMsg, location, method, line);
    }

    /**
     * 지정된 Logger를 사용하여 주어진 로그 레벨에 따라 메시지를 출력한다.
     *
     * @param logger 로그를 출력할 Logger 객체
     * @param level  출력할 로그 레벨
     */
    public void log(Logger logger, Level level) {
        switch (level) {
            case ERROR -> error(logger);
            case WARN -> warn(logger);
            case INFO -> info(logger);
            case DEBUG -> debug(logger);
            case TRACE -> trace(logger);
        }
    }

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

    /**
     * 주어진 Throwable 객체로부터 ErrorLogger 객체를 생성한다.
     *
     * @param t ErrorLogger 생성을 위한 원본 Throwable 객체
     * @return 생성된 ErrorLogger 객체
     */
    public static ErrorLogger of(final Throwable t) {
        Throwable cause = findCause(t);
        ErrorLoggerBuilder builder = ErrorLogger.builder()
                .name(t.getClass().getSimpleName()).msg(t.getMessage())
                .causeName(cause.getClass().getName()).causeMsg(cause.getMessage());

        StackTraceElement element = U.first(cause.getStackTrace());

        if (element != null) {
            builder.location(element.getClassName())
                    .method(element.getMethodName())
                    .line(element.getLineNumber());
        }
        return builder.build();
    }

    private static Throwable findCause(final Throwable t) {
        Throwable cause = t.getCause();

        if (cause == null) {
            return t;
        }
        return t.equals(cause) ? cause : findCause(cause);
    }

    /**
     * 로그 메시지의 심각도를 표현하는 열거형 클래스.
     *
     * <p>
     * 이 클래스는 로그 레벨을 나타내며, 로그 메시지가 가지는 중요도 또는 심각도를 구분하는 데 사용된다. 로그 메시지는 각 레벨에 따라 처리되며, 레벨의 순서는 NONE,
     * TRACE, DEBUG, INFO, WARN, ERROR이다.
     * </p>
     *
     * <ul>
     * <li>NONE: 로그 레벨이 설정되지 않음을 나타냄.</li>
     * <li>TRACE: 상세 디버깅 정보를 나타냄.</li>
     * <li>DEBUG: 일반적인 디버깅 정보를 나타냄.</li>
     * <li>INFO: 정보를 나타내는 메시지를 나타냄.</li>
     * <li>WARN: 경고를 나타내는 메시지를 나타냄.</li>
     * <li>ERROR: 오류 메시지를 나타냄.</li>
     * </ul>
     *
     * <p>
     * 각 레벨은 특정 상황에서 로그 메시지가 기록될 필요성을 정의하며,
     * 예를 들어, TRACE 는 아주 세부적인 디버깅에 사용되며 ERROR는 실행 중 발생한 중대한 문제를 기록하는 데 사용된다.
     * </p>
     */
    public enum Level {
        NONE,
        TRACE,
        DEBUG,
        INFO,
        WARN,
        ERROR
    }
}