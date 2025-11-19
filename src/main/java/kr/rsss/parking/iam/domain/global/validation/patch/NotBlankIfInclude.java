package kr.rsss.parking.iam.domain.global.validation.patch;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 특정 필드가 포함된 경우 해당 필드가 비어 있지 않은 문자열이어야 함을 명시하는 어노테이션.
 *
 * <p>이 어노테이션은 특정 필드가 패치 요청에 포함된 경우, 해당 필드의 값이 공백 문자열이 아닌
 * 유효한 값이어야 함을 보장하기 위해 사용된다. 주로 유효성 검증 과정에서 활용되며, 필드 수준에서 적용된다.</p>
 *
 * <p>어노테이션이 적용된 필드는 패치 요청에 포함된 경우 반드시 비어 있지 않은 문자열이어야 한다.
 * 이를 통해 데이터의 정확성과 무결성을 유지할 수 있다.</p>
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotBlankIfInclude {
    int min() default 0;
    String message() default "";
}
