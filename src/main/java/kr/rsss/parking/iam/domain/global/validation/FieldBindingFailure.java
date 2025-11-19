package kr.rsss.parking.iam.domain.global.validation;

import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.FieldError;

/**
 * {@code FieldBindingFailure} 클래스는 필드 바인딩 오류 정보를 나타내는 불변 객체이다.
 * <p>
 * 필드 바인딩 실패에 대한 필드명, 거부된 값, 오류 메시지를 저장하며, 해당 정보는 주로 유효성 검증 또는 데이터 바인딩 중 발생한 문제를 설명하는 데 사용된다. 이 클래스는
 * {@code FieldError} 객체로부터 직접 생성할 수 있는 생성자를 제공한다.
 * <p>
 * 클래스는 불변성을 유지하며, 직렬화 가능한 JSON 표현을 생성하기 위해 {@code toString()} 메서드를 재정의한다.
 */
@RequiredArgsConstructor
@EqualsAndHashCode
@Getter
public final class FieldBindingFailure {

    private final String name;
    private final Object value;
    private final String message;

    /**
     * {@code FieldBindingFailure} 클래스의 생성자로, {@code FieldError} 객체를 기반으로 필드 바인딩 실패 정보를 초기화한다.
     *
     * @param error 바인딩 오류를 나타내는 {@code FieldError} 객체로, 오류 필드명, 거부된 값, 기본 오류 메시지 정보를 포함한다.
     *              {@code null}을 허용하지 않는다.
     */
    public FieldBindingFailure(@NonNull final FieldError error) {
        this(error.getField(), error.getRejectedValue(), error.getDefaultMessage());
    }

    @Override
    public String toString() {
        return U.toFullJson(this);
    }
}
