package kr.rsss.parking.iam.domain.global.commons.demand;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.commons.lang.map.FieldMap;
import kr.rsss.parking.iam.domain.global.validation.patch.NotBlankIfInclude;
import kr.rsss.parking.iam.domain.global.validation.patch.NotEmptyIfIncluded;
import kr.rsss.parking.iam.domain.global.validation.patch.NotNullIfIncluded;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 클라이언트의 수정 요청을 처리하기 위한 데이터를 정의한 클래스.
 *
 * <p>
 * 이 클래스는 `Demand`를 상속받아 확장된 기능을 제공하며, 특정 필드에 대한 수정 요청을 명시적으로 표현할 수 있는 기능을 포함한다. `fields` 집합을 통해 수정
 * 대상 필드의 이름을 관리하고, 유효성 검사를 수행하여 요청의 정확성을 보장한다.
 * </p>
 *
 * <p>
 * 필요한 경우, 각 필드 값에 대해 커스텀 어노테이션(`NotNullIfIncluded`, `NotBlankIfInclude`, `NotEmptyIfIncluded`)을
 * 사용하여 보다 세부적인 유효성 검사를 지원한다.
 * </p>
 *
 * <p>
 * 값의 유효성 검사는 다음과 같은 조건 하에 이루어진다:
 * <ul>
 * <li>`fields` 집합에 포함된 필드에 한해 검사를 수행한다.</li>
 * <li>해당 필드가 어노테이션 조건을 충족하지 않을 경우, 수정 요청은 유효성이 결여됨을 나타낸다.</li>
 * </ul>
 * </p>
 *
 * <p>
 * 주요 기능:
 * <ul>
 * <li>수정 대상 필드 집합 관리</li>
 * <li>주어진 필드가 수정 요청에 포함되었는지 확인</li>
 * <li>수정 대상 필드에서 특정 필드를 제거</li>
 * <li>유효성 검사를 통해 모든 필드 값 검증</li>
 * </ul>
 * </p>
 */
@Getter
@Setter
@Schema(description = "부분 수정 요청")
public class PatchDemand extends Demand {

    /**
     * 수정 대상 필드를 저장하는 집합을 나타냄.
     * <p>
     * `PatchDemand` 클래스에서 사용되며, 특정 필드에 대한 수정 요청을 지정하기 위해 활용됨. 값이 비어 있지 않아야 하며, 수정 요청이 포함된 필드명을 문자열로
     * 포함함.
     * <p>
     * 유효성 검사를 통해 `NotNullIfIncluded`, `NotBlankIfInclude`, `NotEmptyIfIncluded`와 같은 어노테이션 조건을 만족하도록
     * 보장함.
     */
    @NotEmpty
    @Schema(description = "수정 대상 필드 이름 목록", example = "[\"name\", \"cellphone\"]")
    private Set<String> fields = new HashSet<>();

    /**
     * 주어진 필드 이름이 수정 대상 필드 집합에 포함되어 있는지 여부를 확인한다.
     *
     * @param fieldName 확인하고자 하는 필드 이름. null이 아니어야 하며, 비어 있어서는 안 된다.
     * @return 수정 대상 필드 집합에 해당 필드 이름이 포함되어 있으면 true를 반환하고, 그렇지 않으면 false를 반환한다.
     */
    public boolean includes(@NonNull final String fieldName) {
        return U.contains(fields, fieldName);
    }

    /**
     * 지정된 필드 이름을 수정 대상 필드 집합에서 제거한다.
     *
     * @param fieldName 수정 대상에서 제외할 필드 이름. null이 아니어야 하며, 비어 있어서는 안 된다.
     */
    public void ignore(@NonNull final String fieldName) {
        fields.remove(fieldName);
    }

    /**
     * 필드에 정의된 제약 조건(NotNullIfIncluded, NotBlankIfInclude, NotEmptyIfIncluded)에 따라 값이 유효한지 검증한다.
     * <p>
     * 각 필드가 `fields` 집합에 포함되어 있을 경우, 어노테이션 조건에 따라 값이 null, 비어 있거나(blank 포함) 비어 있는 컬렉션/배열인지 확인한다.
     * 조건을 만족하지 않는 필드가 존재하면 false를 반환한다.
     *
     * @return 모든 유효성 조건을 만족하면 true를 반환하며, 그렇지 않을 경우 false를 반환한다.
     */
    @AssertTrue(message = "값이 없거나 비었습니다.")
    public boolean isValidNullity() {
        final FieldMap fieldMap = FieldMap.from(this);

        for (final Field field : fieldMap.findAll()) {
            Object value;

            try {
                value = field.get(this);
            } catch (IllegalArgumentException | IllegalAccessException e) {
                return false;
            }
            if (!includes(field.getName())) {
                continue;
            }
            if (field.isAnnotationPresent(NotNullIfIncluded.class)) {
                if (value == null) {
                    return false;
                }
            } else if (field.isAnnotationPresent(NotBlankIfInclude.class)) {
                if (!(value instanceof String) || U.isBlank((String) value)) {
                    return false;
                }
            } else if (field.isAnnotationPresent(NotEmptyIfIncluded.class)) {
                if (value == null) {
                    return false;
                }
                if (value.getClass().isArray()) {
                    if (U.isEmpty((Object[]) value)) {
                        return false;
                    }
                } else if (value instanceof Collection) {
                    if (U.isEmpty((Collection<?>) value)) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        return true;
    }
}

