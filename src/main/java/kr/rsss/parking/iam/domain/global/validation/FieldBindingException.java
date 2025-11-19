package kr.rsss.parking.iam.domain.global.validation;

import jakarta.annotation.Nonnull;
import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.Getter;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * {@code FieldBindingException} 클래스는 필드 바인딩 실패를 나타내는 런타임 예외 클래스이다.
 * <p>
 * 이 클래스는 여러 개의 {@code FieldBindingFailure} 객체를 캡슐화하여, 필드 수준에서 발생한 바인딩 오류를 관리하고, 이를 체계적으로 누적하거나 병합할
 * 수 있는 기능을 제공한다. 주요 용도는 입력 데이터 유효성 검사 또는 데이터 바인딩 과정에서 발생한 복수개의 오류를 수집하고 처리하는 것이다.
 * <p>
 * {@code FieldBindingException}은 최종 클래스이며, 이 클래스를 상속할 수 없다. 또한, 예외 메시지와 함께 실패 정보를 JSON 포맷으로 출력하기 위해
 * {@code toString()} 메서드가 재정의되어 있다.
 */
@Getter
public final class FieldBindingException extends RuntimeException {

    private final List<FieldBindingFailure> failures = new ArrayList<>();

    /**
     * 주어진 필드 바인딩 실패 정보를 예외 객체의 실패 목록에 추가한다.
     *
     * @param failure 추가할 {@code FieldBindingFailure} 객체. 필드 바인딩 실패를 나타내며 {@code null}을 허용하지 않는다.
     */
    public void addFailure(@NonNull final FieldBindingFailure failure) {
        this.failures.add(failure);
    }

    /**
     * 주어진 {@code FieldBindingFailure} 객체의 컬렉션을 예외 객체의 실패 목록에 추가한다.
     *
     * @param failures 추가할 {@code FieldBindingFailure} 객체들의 컬렉션. 각각의 객체는 필드 바인딩 실패를 나타내며
     *                 {@code null}을 허용하지 않는다.
     */
    public void addFailure(@NonNull Collection<FieldBindingFailure> failures) {
        this.failures.addAll(failures);
    }

    /**
     * 주어진 {@code FieldBindingException} 객체의 실패 목록을 현재 예외 객체의 실패 목록에 병합한다.
     *
     * @param e 병합할 {@code FieldBindingException} 객체. 필드 바인딩 실패 정보를 포함하며 {@code null}을 허용하지 않는다.
     */
    public void merge(@Nonnull final FieldBindingException e) {
        this.failures.addAll(e.failures);
    }

    /**
     * {@code FieldBindingException} 객체의 컬렉션에서 실패 목록을 추출하여 현재 예외 객체의 실패 목록에 병합한다.
     *
     * @param exceptions 병합할 {@code FieldBindingException} 객체들의 컬렉션. 각 객체는 필드 바인딩 실패 정보를 포함하며
     *                   {@code null}을 허용하지 않는다.
     */
    public void merge(@Nonnull final Collection<FieldBindingException> exceptions) {
        for (final FieldBindingException e : exceptions) {
            this.failures.addAll(e.failures);
        }
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(super.toString());

        if (!failures.isEmpty()) {
            builder.append("\n").append(U.toFullJson(this.failures));
        }
        return builder.toString();
    }
}

