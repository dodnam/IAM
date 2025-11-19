package kr.rsss.parking.iam.domain.global.validation.time;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * {@code TimeValidator} 클래스는 {@link ConstraintValidator}를 구현하여 시간 형식의 유효성을 검사한다.
 *
 * <p>이 클래스는 {@link Time} 어노테이션과 함께 사용되며, 지정된 형식과 패턴에 따라
 * 입력된 문자열이 유효한 시간 표현인지 검증한다.</p>
 *
 * <p>형식은 {@link Time.Type}을 통해 지정되며,
 * 기본적으로 DATE, TIME, DATETIME, PRECISE_DATETIME, ISO_DATETIME, PATTERN을 지원한다.</p>
 *
 * <p>패턴 기반의 유효성 검증을 위해 특정 패턴을 지정할 수 있으며,
 * 검증 로직은 {@link DateTimeFormatter}를 사용하여 수행된다.</p>
 *
 * <p>검증에 실패할 경우, 로그를 통해 디버그 정보를 기록하며, 불완전한 패턴 지정의 경우 예외를 발생시킨다.</p>
 *
 * <p>입력 값이 {@code null}인 경우, 자동으로 유효하다고 판단한다.</p>
 */
@Slf4j
public class TimeValidator implements ConstraintValidator<Time, String> {

    private Time.Type type;
    private String pattern;

    @Override
    public void initialize(Time constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        type = constraintAnnotation.type();
        pattern = constraintAnnotation.pattern();
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null) {
            return true;
        }
        DateTimeFormatter formatter = getFormatter();
        try {
            formatter.withResolverStyle(ResolverStyle.STRICT).parse(s);
            return true;
        } catch (DateTimeParseException | IllegalStateException e) {
            log.debug("[condor] 날짜 검증 실패 => value={}, formatter={}, message={}",
                    s, formatter, e.getMessage());
            return false;
        }
    }

    private DateTimeFormatter getFormatter() {
        return switch (type) {
            case DATE -> U.DATE_FORMATTER;
            case TIME -> U.TIME_FORMATTER;
            case DATETIME -> U.DATETIME_FORMATTER;
            case PRECISE_DATETIME -> U.PRECISE_DATETIME_FORMATTER;
            case ISO_DATETIME -> DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            case PATTERN -> {
                if (U.isBlank(pattern)) {
                    throw new IllegalStateException("[condor] pattern 정의가 없습니다.");
                }
                yield DateTimeFormatter.ofPattern(pattern);
            }
        };
    }
}