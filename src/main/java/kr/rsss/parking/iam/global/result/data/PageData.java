package kr.rsss.parking.iam.global.result.data;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.global.repository.utils.paging.PageOrder;
import lombok.Getter;
import lombok.NonNull;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * {@link PageData} 클래스는 페이징 처리와 관련된 데이터를 관리하고 제공하기 위한 불변 객체이다.
 *
 * <p>
 * 이 클래스는 사용자 요청에 따라 특정 페이지 데이터를 정의하고, 페이징 처리를 위한 정보를 제공한다. 각각의 {@code PageData} 객체는 페이지 번호, 페이지 크기,
 * 정렬 정보, 전체 항목 수, 전체 페이지 수 및 현재 페이지에 포함된 항목 리스트를 포함한다.
 * </p>
 *
 * <p>
 * 페이징 데이터는 일반적으로 API 응답 또는 데이터베이스 결과를 효율적으로 분할하기 위해 사용된다. 이 클래스는 페이징 메타데이터와 데이터 항목 리스트 간의 명확한 구분을
 * 제공하여 다양한 페이징 처리 요구 사항을 충족할 수 있다. {@link PageOrder}와 같은 별도의 클래스와 함께 사용하여 정렬 기준과 방향을 명시적으로 관리할 수
 * 있다.
 * </p>
 *
 * @param <T> 현재 페이지 내 데이터 항목 타입을 나타낸다. 제네릭 타입을 사용하여 다양한 데이터 타입과 함께 동작할 수 있도록 설계되었다.
 */
@Getter
@Schema(description = "페이징이 적용된 데이터 목록 및 부가 정보")
public final class PageData<T> {

    /**
     * 페이지 번호를 나타내는 필드.
     *
     * <p>
     * 이 필드는 요청하려는 페이지를 지정하는 역할을 한다. 페이지 번호는 0부터 시작하며, 기본적으로 0은 첫 번째 페이지를 의미한다.
     * </p>
     *
     * <p>
     * {@link PageData} 클래스 내부에서 페이징 데이터를 처리하거나 계산할 때 사용된다.
     * </p>
     */
    @Schema(description = "페이지 번호", example = "0")
    private final int page;

    /**
     * 페이지 크기를 나타내는 필드.
     *
     * <p>
     * 각 페이지에 포함될 항목의 수를 정의한다. 이 값은 페이징 데이터를 구축할 때 사용되며, 사용자가 요청한 페이지 크기를 기반으로 전체 데이터를 분할하는 데 기여한다.
     * </p>
     */
    @Schema(description = "페이지 당 데이터 개수", example = "20")
    private final int size;

    /**
     * 데이터 정렬 정보를 담고 있는 리스트.
     *
     * <p>
     * 이 변수는 페이지 데이터의 정렬 기준과 방향을 나타내는 {@link PageOrder} 객체들의 불변 리스트를 저장한다. 정렬 기준은 데이터를 특정 필드에 따라
     * 오름차순 또는 내림차순으로 정렬하기 위해 사용된다. 각 {@link PageOrder} 객체는 대상 필드와 정렬 방향을 명시적으로 정의하고 있다.
     * </p>
     *
     * <p>
     * 주로 페이징 처리 구현에서 특정 페이지 데이터를 조회하거나 정렬할 때 활용되며, 초기화 이후에는 변경할 수 없다. 이 변수는 {@code PageData} 클래스 생성
     * 시 필수 값으로 제공된다.
     * </p>
     *
     * @see PageOrder
     */
    @Schema(description = "정렬 방식")
    private final List<PageOrder> orders;

    /**
     * 전체 데이터 항목의 총 개수를 나타내는 값.
     *
     * <p>
     * 페이징 처리에서 전체 항목 수를 저장하며, 이는 사용자가 요청한 페이지의 계산이나 페이징 메타데이터를 생성하기 위해 사용된다.
     * </p>
     *
     * <p>
     * 예를 들어, 전체 항목 수를 기반으로 전체 페이지 수를 계산하거나, 사용 가능한 마지막 페이지를 확인할 때 참조한다.
     * </p>
     */
    @Schema(description = "총 데이터 개수", example = "1923")
    private final long itemCnt;

    /**
     * 전체 페이지 수를 나타내는 변수.
     *
     * <p>
     * 주어진 전체 항목 수와 페이지 크기를 기반으로 계산된 값이다. 이 값은 데이터가 몇 개의 페이지로 나뉘어지는지를 나타내며, 페이지 번호는 0부터 시작한다.
     * </p>
     *
     * <p>
     * 예를 들어, 전체 항목이 50개이고 페이지 크기가 10인 경우, 이 값은 5로 설정된다. 모든 데이터의 페이지 매김 작업에서 참조된다.
     * </p>
     */
    @Schema(description = "총 페이지 개수", example = "193")
    private final int pageCnt;

    /**
     * 현재 페이지에 포함된 항목들의 리스트를 나타내는 변수.
     *
     * <p>
     * 이 변수는 페이징 처리된 데이터 중 특정 페이지에서 실제로 조회된 항목들을 저장한다. 리스트는 제네릭 타입이며, 각 항목은 데이터 모델이나 DTO(Data
     * Transfer Object) 등으로 구성될 수 있다.
     * </p>
     *
     * <p>
     * 항상 null이 아닌 값으로 초기화되어야 하며, 빈 리스트일 수는 있으나 null 값을 가질 수 없다.
     * </p>
     */
    @NonNull
    @Schema(description = "데이터 목록")
    private final List<T> items;

    /**
     * PageData 생성자는 페이지 번호, 페이지 크기, 정렬 정보, 전체 항목 수, 현재 페이지에 포함된 항목 리스트를 기반으로 페이징 데이터를 초기화한다.
     *
     * @param page    페이지 번호를 나타내는 정수 값. 0부터 시작하며 요청하려는 페이지를 정의한다.
     * @param size    페이지 크기를 나타내는 정수 값. 각 페이지에 포함될 항목 수를 정의한다.
     * @param orders  데이터를 정렬하기 위한 기준과 방향을 정의하는 {@link PageOrder} 리스트.
     * @param itemCnt 전체 항목 수를 나타내는 긴 정수 값. 데이터의 총 항목 수를 제공한다.
     * @param items   현재 페이지에 포함된 항목들의 리스트. 조회된 데이터 항목을 나타낸다.
     */
    public PageData(final int page, final int size, @NonNull final List<PageOrder> orders,
                    final long itemCnt, @NonNull final List<T> items) {
        this.page = page;
        this.size = size;
        this.orders = orders;

        this.itemCnt = itemCnt;
        this.pageCnt = calcPageCount(this.itemCnt, this.size);
        this.items = items;
    }

    /**
     * 페이지 번호, 페이지 크기, 정렬 정보, 전체 항목 수, 현재 페이지 항목 리스트 및 변환 함수로 구성된 데이터를 기반으로 페이징 데이터를 초기화하는 생성자.
     *
     * @param page      페이지 번호를 나타내는 정수 값. 0부터 시작하여 요청하려는 페이지를 정의한다.
     * @param size      페이지 크기를 나타내는 정수 값. 각 페이지에 포함될 항목의 수를 정의한다.
     * @param orders    정렬 기준과 방향을 정의하는 {@link PageOrder} 리스트. 데이터를 정렬하기 위한 정보를 제공한다.
     * @param itemCnt   전체 항목 수를 나타내는 값. 데이터를 페이징 처리할 때 총 항목 수에 해당한다.
     * @param items     현재 페이지에 포함된 항목들의 리스트. 조회된 데이터 항목을 나타낸다.
     * @param converter 항목을 변환하는 함수. 입력 데이터를 변환하여 원하는 타입으로 매핑하는 {@link Function} 객체.
     */
    public <F> PageData(final int page, final int size, @NonNull final List<PageOrder> orders,
                        final long itemCnt, @NonNull final List<F> items,
                        @NonNull final Function<F, T> converter) {
        this.page = page;
        this.size = size;
        this.orders = orders;

        this.itemCnt = itemCnt;
        this.pageCnt = calcPageCount(this.itemCnt, this.size);
        this.items = items.stream().map(converter).collect(Collectors.toList());
    }

    private int calcPageCount(long itemCnt, int size) {
        return (int) (1 + ((itemCnt - 1) / size));
    }
}
