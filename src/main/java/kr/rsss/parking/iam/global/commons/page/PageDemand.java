package kr.rsss.parking.iam.global.commons.page;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import kr.rsss.parking.iam.global.commons.U;
import kr.rsss.parking.iam.global.commons.demand.Demand;
import kr.rsss.parking.iam.global.commons.lang.map.FieldMap;
import kr.rsss.parking.iam.global.validation.patch.NotBlankIfInclude;
import kr.rsss.parking.iam.global.validation.patch.NotEmptyIfIncluded;
import kr.rsss.parking.iam.global.validation.patch.NotNullIfIncluded;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 페이지 요청에 사용되는 요청 변수 객체를 나타내는 클래스.
 *
 * <p>
 * 이 클래스는 특정 페이지와 사이즈로 데이터 조회를 위한 정보를 제공한다. 또한, 정렬 순서를 설정하여 결과 데이터를 원하는 순서로 정렬할 수 있는 기능을 포함한다.
 * </p>
 *
 * <p>
 * 페이지 정보는 기본적으로 0부터 시작하는 페이지 인덱스와 각 페이지에 포함될 항목의 수를 포함한다. 정렬 기준은 문자열 배열 형태로 제공하며, 이를 통해 다중 정렬 기준을
 * 지정할 수 있다.
 * </p>
 */
@Getter
@Setter
@Schema(description = "페이징이 적용된 조회 요청")
public class PageDemand extends Demand {


    @Min(0)
    @Schema(description = "페이지 번호", example = "0", defaultValue = "0")
    private int page = 0;

    @Min(1)
    @Schema(description = "페이지 당 데이터 개수", example = "20", defaultValue = "20")
    private int size = 20;

    /**
     * 데이터를 정렬하는 기준을 나타내는 문자열 배열.
     *
     * <p>
     * 이 변수는 결과 데이터를 특정 속성 또는 속성들의 조합에 따라 정렬하기 위해 사용된다. 정렬 기준은 배열 형태로 정의되며, 각 항목은 정렬하려는 속성 이름과 정렬
     * 방향(예: ASC 또는 DESC)을 포함한다. 여러 개의 속성 기준을 설정하여 우선순위를 두고 정렬할 수 있다.
     * </p>
     *
     * <p>
     * 예를 들어, "name,ASC"는 이름 순으로 오름차순 정렬을 의미하며, "age,DESC"는 나이를 기준으로 내림차순 정렬을 나타낸다. 이때 ASC는 생략될 수
     * 있다. 배열의 각 항목은 별도의 정렬 조건을 지정하며 설정된 순서대로 정렬 우선순위가 결과적으로 아래 예시와 같이 속성 이름과 정렬 뱡항이 순서대로 저장된 형태를
     * 가진다.
     * </p>
     *
     * <p>예: <code>["name", "created", "DESC"]</code></p>
     */
    @Schema(description = "페이지 정렬 방식", example = "[\"created\", \"DESC\", \"name\", \"DESC\"]")
    private String[] sort;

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

            if (field.isAnnotationPresent(NotBlankIfInclude.class)) {
                if (!(value instanceof String) || U.isBlank((String) value)) {
                    return true; // null 또는 공백 허용
                }

                NotBlankIfInclude annotation = field.getAnnotation(NotBlankIfInclude.class);

                if (((String) value).length() < annotation.min()) {
                    return false;
                }
            }
        }
        return true;
    }
}