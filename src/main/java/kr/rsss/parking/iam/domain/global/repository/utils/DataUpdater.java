package kr.rsss.parking.iam.domain.global.repository.utils;

import kr.rsss.parking.iam.domain.global.utils.ChangeAwareEntity;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import lombok.NonNull;
import org.jooq.*;
import org.jooq.impl.SQLDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static org.jooq.impl.DSL.field;

/**
 * 데이터 업데이트 처리를 위한 클래스.
 * <p>
 * 이 클래스는 데이터베이스 엔터티의 변경된 필드 정보를 추적하여, 해당 필드에 대해 조건부 업데이트 작업을 수행할 수 있도록 한다. 업데이트 작업은 특정 조건을 기반으로
 * 실행되며, 변경된 필드 정보와 수정 정보를 업데이트에 반영한다.
 * </p>
 *
 * <p>
 * 주요 기능:
 * <ul>
 *   <li>엔터티의 변경된 필드 추적 및 업데이트.</li>
 *   <li>쿼리 조건 설정.</li>
 *   <li>필드별 업데이트 로직 설정.</li>
 *   <li>수정자 및 수정 일시 정보 반영.</li>
 * </ul>
 * </p>
 */
public class DataUpdater {

    private static final String MODIFIER_ID = "modifier_id";
    private static final String MODIFIER_NAME = "modifier_name";
    private static final String MODIFIED = "modified";

    private final ChangeAwareEntity entity;

    private UpdateSetStep<?> sql;
    private Condition condition;
    private final Map<String, UnaryOperator<UpdateSetStep<?>>> updates = new HashMap<>();

    private DataUpdater(@NonNull final ChangeAwareEntity entity,
                        @NonNull final DSLContext dsl, @NonNull final Table<?> table) {
        this.entity = entity;
        this.sql = dsl.update(table);
    }

    /**
     * 필드 이름과 해당 필드에 적용할 업데이트 로직을 설정한다.
     *
     * @param name   업데이트 대상 필드 이름
     * @param update 필드 업데이트 로직. {@link UnaryOperator}를 사용하여 SQL 업데이트 쿼리를 수정할 수 있다.
     * @return 수정된 업데이트 로직을 포함하는 {@link DataUpdater} 객체
     */
    public DataUpdater set(@NonNull final String name,
                           @NonNull final UnaryOperator<UpdateSetStep<?>> update) {
        updates.put(name, update);
        return this;
    }

    /**
     * 데이터를 업데이트할 조건을 설정한다.
     *
     * @param condition 조건을 생성하는 {@link Supplier}. 이 공급자는 {@link Condition} 객체를 반환하며, 반환된 조건은 업데이트
     *                  작업에 사용된다.
     * @return 조건이 설정된 {@link DataUpdater} 객체
     */
    public DataUpdater where(@NonNull final Supplier<Condition> condition) {
        this.condition = condition.get();
        return this;
    }

    /**
     * 데이터를 업데이트할 조건을 설정한다.
     *
     * @param condition {@link Condition} 객체로 표현되는 업데이트 조건. 지정된 조건은 업데이트 작업을 수행할 때 사용된다.
     * @return 조건이 설정된 {@link DataUpdater} 객체
     */
    public DataUpdater where(@NonNull final Condition condition) {
        this.condition = condition;
        return this;
    }

    /**
     * 엔터티의 변경된 필드를 기반으로 데이터베이스 업데이트 작업을 수행한다.
     * <p>
     * 주어진 수정자 정보와 사전 정의된 필드 업데이트 로직을 사용하여 업데이트를 수행한다. 엔터티가 변경되지 않았고 수정자 정보가 제공되지 않을 경우 작업을 종료한다. 작업
     * 완료 후 엔터티의 변경 기록을 초기화한다.
     * </p>
     *
     * @param modification 수정자 정보를 포함하는 {@link ActionTag} 객체. 수정자 UID, 이름, 수정 시각 정보를 제공하며, null일 수
     *                     있다.
     */
    public void update(final ActionTag modification) {
        if (entity.isUnchanged() && modification == null) {
            return;
        }
        for (final String changedField : entity.getChanges()) {
            UnaryOperator<UpdateSetStep<?>> update = updates.get(changedField);
            if (update != null) {
                sql = update.apply(sql);
            }
        }
        if (modification != null) {
            sql = sql
                    .set(field(MODIFIER_ID, SQLDataType.VARCHAR(150)), modification.getId())
                    .set(field(MODIFIED, SQLDataType.LOCALDATETIME), modification.getActed());
        }
        if (sql instanceof UpdateSetMoreStep<?> updater) {
            updater.where(condition).execute();
            entity.cleanChanges();
        }
    }

    /**
     * 엔터티의 변경된 필드를 기반으로 데이터베이스 업데이트 작업을 수행한다.
     * <p>
     * 엔터티가 변경된 상태인지 확인하고, 기본 값으로 null 수정자 정보를 사용하여 사전 정의된 필드 업데이트 로직에 따라 업데이트 작업을 처리한다. 업데이트 후 엔터티의
     * 변경 기록을 초기화한다.
     * </p>
     */
    public void update() {
        update(null);
    }

    /**
     * 주어진 엔터티, DSL 컨텍스트, 테이블 정보를 기반으로 {@link DataUpdater} 객체를 생성한다.
     *
     * @param entity 변경 사항을 추적하는 {@link ChangeAwareEntity} 객체. 업데이트를 수행할 엔터티를 제공한다.
     * @param dsl    데이터베이스와 상호작용하기 위한 {@link DSLContext} 객체. 업데이트 쿼리를 실행하기 위해 사용된다.
     * @param table  업데이트 대상 테이블을 나타내는 {@link Table} 객체. 데이터베이스에서 수정 작업을 수행할 테이블을 지정한다.
     * @return 초기화된 {@link DataUpdater} 객체. 지정된 엔터티, DSL 컨텍스트, 테이블 정보를 기반으로 업데이트 작업을 수행할 수 있다.
     */
    public static DataUpdater of(@NonNull final ChangeAwareEntity entity,
                                 @NonNull final DSLContext dsl, @NonNull final Table<?> table) {
        return new DataUpdater(entity, dsl, table);
    }
}