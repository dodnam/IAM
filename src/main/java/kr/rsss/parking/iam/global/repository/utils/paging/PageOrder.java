package kr.rsss.parking.iam.global.repository.utils.paging;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.global.commons.U;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 데이터 정렬 조건을 나타내는 클래스.
 *
 * <p>
 * 이 클래스는 데이터를 정렬할 때 필요한 속성과 방향을 캡슐화한다. 특정 속성을 기준으로 오름차순 또는 내림차순 정렬을 설정할 수 있다. {@link Direction}
 * 열거형을 사용하여 정렬 방향을 지정하며, 정렬 속성과 방향의 조합으로 정렬 조건을 정의한다.
 * </p>
 *
 * <p>
 * PageOrder는 주로 페이징 처리와 함께 사용되어, 결과 데이터를 특정 기준에 따라 정렬하는 데 활용된다.
 * </p>
 */
@SuppressWarnings("ClassCanBeRecord")
@RequiredArgsConstructor
@EqualsAndHashCode
@Getter
@Schema(description = "정렬 방식")
public final class PageOrder {

    /**
     * 정렬 조건에 사용되는 속성 이름을 나타내는 필드.
     *
     * <p>
     * 이 필드는 데이터 정렬 시 참조되는 속성 이름을 저장한다. 예를 들어, 특정 데이터 필드를 기준으로 오름차순 또는 내림차순 정렬을 수행할 때, 해당 속성의 이름을
     * 지정하는데 사용된다. 반드시 null이어서는 안 되며, 유효한 속성 이름 문자열을 가져야 한다.
     * </p>
     */
    @NonNull
    @Schema(description = "정렬 속성 이름", example = "created")
    private final String prop;

    /**
     * 정렬 방향을 나타내는 변수.
     *
     * <p>
     * 데이터를 정렬할 때 사용되는 방향 정보를 저장한다. 이 변수는 {@link Direction} 열거형을 통해 정렬 방향을 오름차순(ASC) 또는 내림차순(DESC)으로
     * 정의한다. PageOrder 클래스 내에서 정렬 로직을 구성하는 주요 요소 중 하나이다.
     * </p>
     */
    @NonNull
    @Schema(description = "정렬 방향", example = "DESC")
    private final Direction dir;

    /**
     * 정렬 방향을 정의하는 열거형 클래스.
     *
     * <p>
     * 데이터 정렬 시 사용할 수 있는 방향을 정의한다. 정렬 방향은 오름차순(ASC)과 내림차순(DESC) 두 가지가 있다. 이 열거형은 정렬 로직에서 방향을 명확히
     * 전달하고 처리하기 위해 사용된다.
     * </p>
     */
    public enum Direction {
        /**
         * 오름차순
         */
        ASC,

        /**
         * 내림차순
         */
        DESC
    }

    /**
     * 정렬 조건을 나타내는 문자열 배열을 기반으로 PageOrder 객체들의 리스트를 생성한다.
     *
     * @param sort 문자열 배열로, 정렬 속성과 방향을 표현한다. 각 값은 정렬 속성 이름 또는 정렬 방향(ASC, DESC)을 나타낸다. 예를 들어,
     *             {"name", "ASC", "age", "DESC"}는 name 속성을 오름차순, age 속성을 내림차순으로 정렬한다.
     * @return PageOrder 객체 리스트. 입력 배열에서 정의된 속성과 방향에 따라 정렬 규칙을 나타낸다. 빈 배열이나 잘못된 데이터가 입력된 경우 빈 리스트를
     * 반환한다.
     */
    public static List<PageOrder> buildPageOrders(String[] sort) {
        List<PageOrder> orders = new ArrayList<>();
        if (U.isEmpty(sort)) {
            return orders;
        }
        String prevToken = null;
        for (String token : sort) {
            if (U.isBlank(token)) {
                continue;
            }
            token = token.trim();
            if ("ASC".equalsIgnoreCase(token)) {
                // 현재 토큰이 정렬 방향이라면 이전 토큰은 속성 이름이다.
                // 따라서 이전 토큰에 담긴 속성 이름과 현재 토큰에 담긴 정렬 방향(오름차순)으로
                // PageOrder 객체를 생성한다.
                if (prevToken != null) {
                    orders.add(new PageOrder(prevToken, PageOrder.Direction.ASC));
                    prevToken = null; // 사용한 이전 토큰은 초기화한다.
                }
                // 만약 이전 토큰이 null이라면 이 토큰은 잘못 들어온 값이므로 무시한다.
            } else if ("DESC".equalsIgnoreCase(token)) {
                // 현재 토큰이 정렬 방향이라면 이전 토큰은 속성 이름이다.
                // 따라서 이전 토큰에 담긴  속성 이름과 현재 토큰에 담긴 정렬 방향(내림차순)으로
                // PageOrder 객체를 생성한다.
                if (prevToken != null) {
                    orders.add(new PageOrder(prevToken, PageOrder.Direction.DESC));
                    prevToken = null; // 사용한 이전 토큰은 초기화한다.
                }
                // 만약 이전 토큰이 null이라면 이 토큰은 잘못 들어온 값이므로 무시한다.
            } else { // 현재 토큰이 정렬 방향이 아니라면 속성 이름이다.
                // 이때 이전 토큰이 있다면 이전 토튼에 대한 정렬 방향이 생략된 것을 의미한다.
                // 따라서 이전 토큰에 담긴  속성 이름과 생략된 정렬 방향(오름차순)으로
                // PageOrder 객체를 생성한다.
                if (prevToken != null) {
                    orders.add(new PageOrder(prevToken, PageOrder.Direction.ASC));
                }
                // 이전 토큰이 없다면 다음 토큰에서 정렬 방향을 얻기 위해
                // 현재 토큰에 대해서는 아무 작업을 하지 않고 이전 토큰에 저장한다.
                // 이전 토큰이 있었더라도 위 로직으로 이미 사용되었을 때도 마찬가지다.
                prevToken = token;
            }
        }
        if (prevToken != null) {
            // 더 이상 확인할 현재 토큰이 없는데, 이전 토큰이 남아 있다면
            // 이전 토튼에 대한 정렬 방향이 생략된 것을 의미한다.
            // 따라서 이전 토큰에 담긴  속성 이름과 생략된 정렬 방향(오름차순)으로
            // PageOrder 객체를 생성한다.
            orders.add(new PageOrder(prevToken, PageOrder.Direction.ASC));
        }
        return orders;
    }
}
