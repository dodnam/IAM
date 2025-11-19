package kr.rsss.parking.iam.domain.global.utils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.commons.demand.Demand;
import kr.rsss.parking.iam.domain.global.commons.demand.PatchDemand;
import kr.rsss.parking.iam.domain.global.commons.easyupdate.EasyUpdateException;
import kr.rsss.parking.iam.domain.global.commons.easyupdate.EasyUpdateIgnore;
import kr.rsss.parking.iam.domain.global.commons.lang.map.FieldMap;
import kr.rsss.parking.iam.domain.global.logging.ChangeDetector;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import kr.rsss.parking.iam.domain.global.validation.FieldBindingException;
import kr.rsss.parking.iam.domain.global.validation.FieldBindingFailure;
import kr.rsss.parking.iam.domain.global.validation.time.Time;
import lombok.Getter;
import lombok.NonNull;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * 엔터티의 변경 상태를 추적하기 위한 추상 클래스.
 * <p>
 * 이 클래스는 필드의 변경 사항을 기록하고, 이를 통해 변경 상태를 확인하거나 변경 기록을 초기화하는 기능을 제공한다. 엔터티 클래스에서 이 클래스를 상속하여, 특정 필드가
 * 변경될 때마다 이를 추적할 수 있다.
 */
public abstract class ChangeAwareEntity {

    final private Set<String> _changes = new HashSet<>();
    @Getter
    @JsonIgnore
    private final Map<String, ChangeDetector.ChangedValue> changesMap = new HashMap<>();

    public void putChanges(Map<String, ChangeDetector.ChangedValue> map) {
        changesMap.putAll(map);
    }

    /**
     * 변경된 필드의 이름들을 반환한다.
     * <p>
     * 반환된 필드 이름들은 수정이 불가능한 {@link Set} 형태로 제공되며, 엔터티에서 변경 사항을 추적하거나 이를 기반으로 추가 작업을 수행할 때 활용된다.
     *
     * @return 변경된 필드 이름들의 불변 {@link Set} 객체
     */
    @JsonIgnore
    public Set<String> getChanges() {
        return Collections.unmodifiableSet(_changes);
    }

    /**
     * 엔터티가 변경되지 않았는지 여부를 확인한다.
     * <p>
     * 필드의 변경 상태를 추적하는 내부 컬렉션이 비어 있는 경우, 엔터티가 변경되지 않았다고 간주한다.
     *
     * @return 엔터티의 상태가 변경되지 않았으면 {@code true}, 그렇지 않으면 {@code false}
     */
    @JsonIgnore
    public boolean isUnchanged() {
        return _changes.isEmpty();
    }

    /**
     * 필드 변경 기록을 초기화한다.
     * <p>
     * 엔터티의 필드 변경 상태를 추적하는 내부 컬렉션을 비워, 모든 변경 기록을 제거한다. 이 메서드를 호출한 후에는 엔터티가 모든 필드에 대해 변경되지 않은 상태로
     * 간주된다.
     */
    public void cleanChanges() {
        _changes.clear();
    }

    protected void setModification(@NonNull final ActionTag modification) {
        throw new UnsupportedOperationException();
    }

    /**
     * 주어진 {@link Demand} 객체와 {@link ActionTag}를 사용하여 엔터티의 상태를 수정하고 반영하는 메서드.
     * <p>
     * 내부적으로 필드 매핑을 수행하고 업데이트를 처리하여 상태 변경을 적용한다.
     *
     * @param demand       필드 상태 변경을 나타내는 {@link Demand} 객체. {@code null}이 될 수 없다.
     * @param modification 수정 작업에 대한 메타데이터를 포함하는 {@link ActionTag} 객체. {@code null}이 될 수 없다.
     */
    public void put(@NonNull final Demand demand, @NonNull final ActionTag modification) {
        final FieldMap demandFields = FieldMap.from(demand);
        update(demandFields, demand, modification);
    }

    /**
     * 주어진 {@link PatchDemand} 객체와 {@link ActionTag} 객체를 사용하여 엔터티의 상태를 수정하고 변경 사항을 반영한다.
     * <p>
     * 내부적으로 필드 매핑을 생성하고, 이를 기반으로 상태를 업데이트하여 변경을 적용한다.
     *
     * @param demand       필드 상태 변경을 나타내는 {@link PatchDemand} 객체. {@code null}이 될 수 없다.
     * @param modification 수정 작업과 관련된 메타데이터를 포함하는 {@link ActionTag} 객체. {@code null}이 될 수 없다.
     */
    public void patch(@NonNull final PatchDemand demand, @NonNull final ActionTag modification) {
        final FieldMap demandFields = FieldMap.from(demand, demand.getFields());
        update(demandFields, demand, modification);
    }

    private void update(FieldMap demandFields, Demand demand,
                        @NonNull final ActionTag modification) {
        final FieldMap objectFields = FieldMap.from(this);
        for (final Field demandField : demandFields.findAll()) {
            if (!demandField.isAnnotationPresent(EasyUpdateIgnore.class)) {
                updateObjectByDemandField(demandField, demand, objectFields);
            }
        }
        setModification(modification);
    }

    private void updateObjectByDemandField(
            final Field demandField, @NonNull final Demand demand, final FieldMap objectFields) {
        try {
            final String fieldName = demandField.getName();
            final Object newValue = demandField.get(demand);
            final Field objectField = objectFields.find(fieldName);
            if (objectField == null) {
                throw newFieldBindingException(fieldName, newValue, "대상 필드를 찾을 수 없습니다.");
            }
            if (isFieldImmutable(fieldName, objectField)) {
                throw newFieldBindingException(fieldName, newValue, "변경할 수 없는 필드입니다.'");
            }

            final Object oldValue = objectField.get(this);
            if (Objects.equals(newValue, oldValue)) {
                return;
            }
            if (newValue == null) {
                if (objectField.isAnnotationPresent(NonNull.class)) {
                    throw newFieldBindingException(fieldName, null, "값은 [null]이 될 수 없습니다.");
                }
                updateField(fieldName, objectField, null);
                return;
            }
            if (demandField.isAnnotationPresent(Time.class)) {
                if (!(newValue instanceof String newText)) {
                    throw newFieldBindingException(fieldName, newValue, "값이 문자열이어야 합니다.");
                }
                final Time time = demandField.getAnnotation(Time.class);
                switch (time.type()) {
                    case DATETIME:
                        updateField(fieldName, objectField, U.parseDateTime(newText));
                        return;
                    case DATE:
                        updateField(fieldName, objectField, U.parseDate(newText));
                        return;
                    case TIME:
                        updateField(fieldName, objectField, U.parseTime(newText));
                        return;
                    case PRECISE_DATETIME:
                        updateField(fieldName, objectField, U.parsePreciseDateTime(newText));
                        return;
                    case ISO_DATETIME:
                        updateField(fieldName, objectField, ZonedDateTime.parse(
                                newText, DateTimeFormatter.ISO_OFFSET_DATE_TIME));
                        return;
                    default:
                        throw newFieldBindingException(
                                fieldName, newValue, "날짜 형식이 지정되어 있어야 합니다.");
                }
            }
            if (newValue instanceof Boolean value && objectField.getType() == LocalDateTime.class) {
                updateField(
                        fieldName, objectField, value == Boolean.TRUE ? LocalDateTime.now() : null);
                return;
            }
            updateField(fieldName, objectField, newValue);
        } catch (IllegalAccessException | IllegalArgumentException | DateTimeParseException e) {
            throw new EasyUpdateException(e);
        }
    }

    private boolean isFieldImmutable(String fieldName, Field objectField) {
        return switch (fieldName) {
            case "uid", "creation", "modification" -> true;
            default -> Modifier.isFinal(objectField.getModifiers())
                    || objectField.isAnnotationPresent(EasyUpdateIgnore.class);
        };
    }

    private FieldBindingException newFieldBindingException(String fieldName, Object newValue,
                                                           String message) {
        final FieldBindingFailure failure = new FieldBindingFailure(fieldName, newValue, message);
        final FieldBindingException exception = new FieldBindingException();
        exception.addFailure(failure);
        return exception;
    }

    private void updateField(String fieldName, Field objectField, Object newValue)
            throws IllegalAccessException {
        objectField.set(this, newValue);
        _changes.add(fieldName);
    }

    /**
     * 필드 값을 변경하고, 변경 사항을 추적하는 메서드.
     * <p>
     * 주어진 필드 값이 이전 값과 달라진 경우, 내부적으로 변경된 필드 이름을 기록한다. 두 값이 null인 경우, 변경되지 않은 것으로 간주한다.
     *
     * @param <T>     필드 값의 데이터 타입
     * @param name    변경 이력을 추적할 필드의 이름. {@code null}이 될 수 없으며, 변경 내용을 구분하기 위한 식별자로 사용된다.
     * @param newData 새로운 필드 값. 비교 대상.
     * @param oldData 이전 필드 값. 비교 대상.
     * @return {@code newData}를 반환하며, 새로운 필드 값을 설정하거나 변경할 때 유용하다.
     */
    protected <T> T registerChange(@NonNull final String name, final T newData, final T oldData) {
        // 둘 다 null이면 같은 것으로 본다.
        if (!Objects.equals(newData, oldData)) {
            _changes.add(name);
        }
        return newData;
    }

    /**
     * 변경 기록에서 주어진 필드 이름을 제거한다.
     * <p>
     * 필드가 더 이상 변경되지 않았거나 변경 기록에서 해당 필드 이름을 제거해야 하는 경우 이 메서드를 호출한다.
     *
     * @param name 변경 기록에서 제거할 필드의 이름. {@code null}이 될 수 없으며, 제거할 필드 이름을 문자열로 지정한다.
     */
    @SuppressWarnings("unused")
    protected void unregisterChange(@NonNull final String name) {
        _changes.remove(name);
    }

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

}

