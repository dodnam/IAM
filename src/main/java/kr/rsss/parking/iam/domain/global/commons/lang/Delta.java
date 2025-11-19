package kr.rsss.parking.iam.domain.global.commons.lang;

import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Delta 클래스는 변경 내용을 나타내는 불변 클래스이다. 이 클래스는 필드로 이름(name), 이전 값(oldVal), 새 값(newVal)을 포함한다. 두 객체의 비교 및
 * 해시 코드 생성이 가능하도록 설계되었다. 또한, 객체 상태를 충분히 표현하는 JSON 문자열로 변환해주는 toString 메서드를 제공한다.
 */
@SuppressWarnings("ClassCanBeRecord")
@RequiredArgsConstructor
@EqualsAndHashCode
@Getter
public final class Delta {

    /**
     * 이 필드는 변경 내용의 식별자 역할을 하는 문자열이다. Delta 클래스의 인스턴스를 생성할 때 반드시 값이 제공되어야 한다. 해당 필드는 null 값을 허용하지
     * 않으며, Delta 객체를 비교하거나 해시 코드를 생성할 때 사용된다.
     */
    @NonNull
    private final String name;

    /**
     * Delta 클래스의 oldVal 필드는 변경되기 이전의 값을 나타낸다. 이 필드는 불변성을 유지하며, Delta 객체를 생성할 때 제공된다. oldVal 필드의 값은
     * 변경 전 상태를 명시적으로 추적하는 데 사용된다.
     */
    private final Object oldValue;

    /**
     * newVal 필드는 변경된 후의 값을 나타낸다. 해당 값은 Delta 객체 생성 시 제공되며, 불변성을 유지한다. 이 필드를 통해 변경 후 상태를 명시적으로 추적할 수
     * 있다.
     */
    private final Object newValue;

    @Override
    public String toString() {
        return U.toFullJson(this);
    }
}
