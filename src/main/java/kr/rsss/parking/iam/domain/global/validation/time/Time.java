package kr.rsss.parking.iam.domain.global.validation.time;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * {@code Time} 어노테이션은 시간 형식의 유효성을 검사하기 위해 필드에 적용하는 제약 조건이다.
 *
 * <p>이 어노테이션은 {@link TimeValidator}와 함께 사용되어, 입력된 문자열이 지정된 시간 형식에
 * 부합하는지를 검증한다.</p>
 *
 * <p>검증할 시간 형식은 필수 인자인 {@code type}을 통해 지정되며, 필요에 따라 {@code pattern}을
 * 사용하여 사용자 정의 형식을 지정할 수 있다.</p>
 *
 * <p>{@code message} 속성을 통해 유효성 검증 실패 시 표시할 오류 메시지를 설정할 수 있다.
 * 기본적으로 "시각이 형식에 맞지 않습니다."라는 메시지를 제공한다.</p>
 *
 * <p>{@code groups}와 {@code payload} 속성은 제약 조건의 그룹화와 부가적 메타 정보를 전달하기 위한 것으로,
 * JSR 380(Java Bean Validation)의 표준 인터페이스를 따른다.</p>
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TimeValidator.class)
public @interface Time {

    String message() default "시각이 형식에 맞지 않습니다.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Type type();

    String pattern() default "";

    /**
     * 다양한 시간 형식을 표현하는 열거형 타입을 정의한다.
     *
     * <ul>
     *   <li>DATE - 기본 날짜 형식 (yyyy-MM-dd)</li>
     *   <li>TIME - 기본 시간 형식 (HH:mm 또는 HH:mm:ss)</li>
     *   <li>DATETIME - 날짜와 시간 형식 (yyyy-MM-dd HH:mm 또는 yyyy-MM-dd HH:mm:ss)</li>
     *   <li>PRECISE_DATETIME - 밀리초까지 포함된 날짜와 시간 형식 (yyyy-MM-dd HH:mm:ss.SSS)</li>
     *   <li>ISO_DATETIME - ISO 8601 형식의 날짜와 시간 (yyyy-MM-dd'T'HH:mm 또는 yyyy-MM-dd'T'HH:mm:ss)</li>
     *   <li>PATTERN - 사용자 지정 패턴을 사용</li>
     * </ul>
     */
    enum Type {
        DATE, // yyyy-MM-dd
        TIME, // HH:mm[:ss]
        DATETIME, // yyyy-MM-dd HH:mm[:ss]
        PRECISE_DATETIME, // yyyy-MM-dd HH:mm:ss.SSS
        ISO_DATETIME, // yyyy-MM-dd'T'HH:mm[:ss]
        PATTERN
    }
}
