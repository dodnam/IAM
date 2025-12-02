package kr.rsss.parking.iam.global.repository.utils;

import kr.rsss.parking.iam.global.commons.U;
import kr.rsss.parking.iam.global.repository.utils.paging.PageOrder;
import kr.rsss.parking.iam.global.result.data.PageData;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.*;
import org.jooq.Record;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 데이터 로딩을 처리하는 클래스. 데이터베이스로부터 페이징된 데이터를 로드하며 정렬과 조건 필터링을 설정할 수 있다.
 *
 * @param <I> 데이터 로드 시 매핑될 객체 타입
 *            <p>
 *            주요 기능: - 지정된 조건과 정렬 기준에 따라 데이터를 로드. - 페이징 관련 설정(페이지 번호, 크기)을 지원. - 함수형 인터페이스를 사용하여
 *            동적으로 정렬 기준 필드를 지정 가능. - 데이터 건수와 리스트를 포함한 페이징된 데이터 반환.
 */
@RequiredArgsConstructor
public final class DataLoader<I> {

    private final DSLContext dsl;
    private final int page;
    private final int size;
    private final List<PageOrder> orders;

    private SelectWhereStep<?> beforeWhere;
    private SelectOnConditionStep<?> beforeWhereWithJoin;
    private Condition condition;
    private Function<String, TableField<?, ?>> tableFieldResolver = (name) -> null;
    private GroupField[] groupByFields;

    /**
     * DataLoader 생성자. 데이터페이징과 관련된 기본 설정을 초기화한다.
     *
     * @param dsl  데이터베이스 작업을 수행하기 위한 {@link DSLContext} 객체
     * @param page 가져올 데이터의 페이지 번호 (0-based index)
     * @param size 한 페이지 내에서 가져올 데이터의 크기
     */
    public DataLoader(DSLContext dsl, int page, int size) {
        this(dsl, page, size, null);
    }

    /**
     * 주어진 SelectWhereStep 객체를 기반으로 데이터를 선택할 수 있도록 설정한다. 이 메서드는 데이터 쿼리를 구성하기 위해 사용된다.
     *
     * @param beforeWhere 데이터 선택 조건이 포함된 {@link SelectWhereStep} 객체
     * @return 현재 {@link DataLoader} 인스턴스
     */
    public DataLoader<I> select(@NonNull final SelectWhereStep<?> beforeWhere) {
        this.beforeWhere = beforeWhere;
        return this;
    }

    public DataLoader<I> selectWithJoin(@NonNull final SelectOnConditionStep<?> beforeWhereWithJoin) {
        this.beforeWhereWithJoin = beforeWhereWithJoin;
        return this;
    }

    /**
     * 지정된 조건을 사용하여 데이터 쿼리에서 조건을 설정한다. 이 메서드는 조건을 동적으로 생성하기 위해 {@link Supplier}를 사용한다.
     *
     * @param conditionSupplier 조건을 제공하는 {@link Supplier} 객체. 해당 {@link Supplier}는 조건이 포함된
     *                          {@link Condition} 객체를 반환해야 한다.
     * @return 현재 {@link DataLoader} 인스턴스
     */
    public DataLoader<I> where(@NonNull final Supplier<Condition> conditionSupplier) {
        this.condition = conditionSupplier.get();
        return this;
    }

    /**
     * 지정된 {@link Condition} 객체를 사용하여 데이터 쿼리에 조건을 설정한다. 이 메서드는 데이터를 필터링하는 데 필요한 조건을 추가하기 위해 사용된다.
     *
     * @param condition 데이터를 필터링하기 위한 {@link Condition} 객체
     * @return 현재 {@link DataLoader} 인스턴스
     */
    public DataLoader<I> where(@NonNull final Condition condition) {
        this.condition = condition;
        return this;
    }

    public DataLoader<I> groupBy(GroupField[] groupByFields) {
        this.groupByFields = groupByFields;
        return this;
    }

    /**
     * 주어진 필드 이름을 테이블 필드로 변환하는 함수를 설정하고, 이를 기준으로 데이터 정렬을 구성한다. 이 메서드는 정렬 조건을 동적으로 정의하고 관리할 수 있도록
     * 한다.
     *
     * @param tableFieldResolver 필드 이름(String)을 입력받아 {@link TableField} 객체로 변환하는 함수
     * @return 현재 {@link DataLoader} 인스턴스
     */
    public DataLoader<I> orderBy(
            @NonNull final Function<String, TableField<?, ?>> tableFieldResolver) {
        this.tableFieldResolver = tableFieldResolver;
        return this;
    }

    /**
     * 데이터 조회 및 페이징 처리를 수행하는 메서드. 주어진 조건에 따라 데이터를 쿼리하고, 결과 데이터를 매핑하여 페이지 단위로 반환한다.
     *
     * @param itemMapper 결과로 반환되는 데이터 레코드를 매핑하는 데 사용되는 {@link RecordMapper} 객체
     * @return 조회된 데이터와 페이징 정보를 포함한 {@link PageData} 객체
     */
    public PageData<I> loadData(@NonNull final RecordMapper<Record, I> itemMapper) {
        SelectConditionStep<?> afterWhere = beforeWhereWithJoin == null ? beforeWhere.where(condition) : beforeWhereWithJoin.where(condition);
        long itemCnt = groupByFields != null ? dsl.fetchCount(afterWhere.groupBy(groupByFields)) : dsl.fetchCount(afterWhere);
        List<I> items = loadList(afterWhere, itemMapper);
        return new PageData<>(page, size, orders, itemCnt, items);
    }

    /**
     * 지정된 {@link RecordMapper}를 사용하여 현재 조건에 따라 데이터를 조회하여 리스트로 반환한다.
     *
     * @param itemMapper 조회된 데이터를 매핑하기 위한 {@link RecordMapper} 객체
     * @return 조회된 데이터가 매핑된 객체 리스트
     */
    public List<I> loadList(@NonNull final RecordMapper<Record, I> itemMapper) {
        SelectConditionStep<?> afterWhere = beforeWhereWithJoin == null ? beforeWhere.where(condition) : beforeWhereWithJoin.where(condition);
        return loadList(afterWhere, itemMapper);
    }

    private List<I> loadList(final SelectConditionStep<?> afterWhere,
                             @NonNull final RecordMapper<Record, I> itemMapper) {
        if (size == Integer.MAX_VALUE) {
            // 전체를 조회한다는 의미이므로 페이징이 필요 없다.
            return groupByFields != null
                    ? afterWhere.groupBy(groupByFields).fetch().map(itemMapper)
                    : afterWhere.fetch().map(itemMapper);
        }

        var selectWHereQuery = (groupByFields != null)
                ? afterWhere.groupBy(groupByFields)
                : afterWhere;

        return selectWHereQuery
                .orderBy(buildSortFields())
                .offset(page * size)
                .limit(size)
                .fetch()
                .map(itemMapper);
    }

    private SortField<?>[] buildSortFields() {
        if (U.isEmpty(orders)) {
            return new SortField<?>[0];
        }
        SortField<?>[] sortFields = new SortField<?>[orders.size()];

        for (int i = 0; i < orders.size(); i++) {
            PageOrder order = orders.get(i);
            String prop = order.getProp();
            TableField<?, ?> tableField = tableFieldResolver.apply(prop);
            if (tableField == null) {
                // tableField가 지정되지 않으면 서비스가 예상하지 못한 속성이므로 생략한다.
                continue;
            }
            if (order.getDir() == PageOrder.Direction.DESC) {
                sortFields[i] = tableField.desc();
            } else {
                sortFields[i] = tableField.asc();
            }
        }
        return sortFields;
    }
}
