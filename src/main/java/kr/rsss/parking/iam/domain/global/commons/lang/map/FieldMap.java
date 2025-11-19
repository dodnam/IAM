package kr.rsss.parking.iam.domain.global.commons.lang.map;

import org.springframework.lang.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

/**
 * FieldMap 클래스는 주어진 객체의 필드와 해당 필드 값을 관리하고 조작하기 위한 유틸리티를 제공합니다. 객체의 필드에 대해 검색, 값 읽기 및 쓰기, 필드 존재 여부
 * 확인 등의 기능을 지원합니다.
 * <p>
 * - 객체의 모든 필드 또는 특정 필드에 대한 맵을 생성할 수 있습니다. - 필드 이름을 통해 필드 값에 접근하거나 조작할 수 있습니다. - 필드 접근 시 적절한 예외 처리를
 * 포함합니다.
 * <p>
 * 이 클래스는 불변(immutable)하며 스레드 안전성을 보장하지 않습니다.
 */
public final class FieldMap {

    private final Object obj;
    private final Map<String, Field> fields;

    private FieldMap(final Object obj, final Map<String, Field> fields) {
        this.obj = obj;
        this.fields = fields;
    }

    /**
     * 주어진 객체로부터 FieldMap 객체를 생성하고 반환한다.
     *
     * @param obj FieldMap 객체를 생성할 대상 객체. null일 경우 비어 있는 FieldMap 객체가 반환된다.
     * @return 생성된 FieldMap 객체.
     */
    public static FieldMap from(final Object obj) {
        return new Builder(obj).build(null);
    }

    /**
     * 주어진 객체와 특정 필드 이름의 컬렉션으로부터 FieldMap 객체를 생성하여 반환한다.
     *
     * @param obj        필드를 기반으로 FieldMap 객체를 생성할 대상 객체. null이면 비어 있는 FieldMap 객체가 반환된다.
     * @param fieldNames 대상 객체로부터 포함할 필드 이름의 컬렉션. null이면 모든 필드를 포함한다.
     * @return 생성된 FieldMap 객체. obj가 null이거나 모든 필드가 필터링된 경우 비어 있는 FieldMap 객체가 반환된다.
     */
    public static FieldMap from(final Object obj, final Collection<String> fieldNames) {
        return new Builder(obj).build(fieldNames);
    }

    /**
     * 주어진 객체와 필드 이름들을 기반으로 FieldMap 객체를 생성하여 반환한다.
     *
     * @param object     필드를 기반으로 FieldMap 객체를 생성할 대상 객체. null이면 비어 있는 FieldMap 객체가 반환된다.
     * @param fieldNames 대상 객체로부터 포함할 필드 이름들의 가변 길이 인자. null이거나 비어 있으면 모든 필드를 포함한다.
     * @return 생성된 FieldMap 객체. object가 null이거나 모든 필드가 필터링된 경우 비어 있는 FieldMap 객체가 반환된다.
     */
    public static FieldMap from(final Object object, String... fieldNames) {
        return new Builder(object).build(List.of(fieldNames));
    }

    /**
     * 주어진 필드 이름을 기반으로 해당 필드를 검색하여 반환합니다.
     *
     * @param fieldName 검색할 필드의 이름. null이거나 해당 이름에 해당하는 필드가 없는 경우 null을 반환합니다.
     * @return 필드 이름에 해당하는 Field 객체. 필드 이름이 존재하지 않을 경우 null.
     */
    @Nullable
    public Field find(final String fieldName) {
        return fields.get(fieldName);
    }

    /**
     * 현재 FieldMap 객체에 포함된 모든 Field 객체의 컬렉션을 반환한다.
     *
     * @return FieldMap 객체에 포함된 모든 Field 객체의 컬렉션. 비어 있을 경우 빈 컬렉션을 반환한다.
     */
    public Collection<Field> findAll() {
        return fields.values();
    }

    /**
     * 현재 FieldMap 객체에 포함된 모든 필드 이름의 집합을 반환한다.
     *
     * @return FieldMap 객체에 포함된 모든 필드 이름의 집합. 비어 있을 경우 빈 집합을 반환한다.
     */
    public Set<String> getNames() {
        return fields.keySet();
    }

    /**
     * 현재 FieldMap 객체에 포함된 필드의 개수를 반환한다.
     *
     * @return FieldMap 객체에 포함된 필드의 개수.
     */
    public int size() {
        return fields.size();
    }

    /**
     * FieldMap 객체가 비어 있는지 여부를 확인한다.
     *
     * @return true이면 FieldMap 객체가 비어 있는 경우이고, false이면 비어 있지 않은 경우이다.
     */
    public boolean isEmpty() {
        return fields.isEmpty();
    }

    /**
     * FieldMap 객체가 비어 있지 않은지 확인한다.
     *
     * @return true이면 FieldMap 객체가 비어 있지 않은 경우이고, false이면 비어 있는 경우이다.
     */
    public boolean isNotEmpty() {
        return !fields.isEmpty();
    }

    /**
     * 주어진 필드 이름이 현재 FieldMap 객체에 포함되어 있는지 확인한다.
     *
     * @param fieldName 확인할 필드의 이름. null일 수 없고, 확인하려는 필드 이름을 나타낸다.
     * @return 필드 이름이 FieldMap 객체에 포함되어 있다면 true, 그렇지 않다면 false.
     */
    public boolean has(final String fieldName) {
        return fields.containsKey(fieldName);
    }

    /**
     * 지정된 필드 이름에 해당하는 값을 반환한다.
     *
     * @param fieldName 값을 검색할 필드의 이름. null이 아니어야 하며, 유효한 필드 이름이어야 한다.
     * @return 지정된 필드 이름에 해당하는 값. 필드에 접근할 수 없거나 필드가 존재하지 않을 경우 null을 반환할 수 있다.
     * @throws NoSuchFieldException   지정된 필드 이름이 존재하지 않을 경우 발생한다.
     * @throws IllegalAccessException 지정된 필드에 접근할 수 없는 경우 발생한다.
     */
    @Nullable
    public Object getValue(final String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        assertFieldExists(fieldName);
        return fields.get(fieldName).get(obj);
    }

    /**
     * 지정된 필드 이름에 해당하는 값을 반환한다. 만약 필드 접근 중 예외가 발생하면 대체 값을 반환한다.
     *
     * @param fieldName 값을 검색할 필드의 이름. null이 아니어야 하며, 유효한 필드 이름이어야 한다.
     * @param fallback  필드 접근 실패 시 반환할 대체 값.
     * @return 지정된 필드 이름에 해당하는 값. 필드에 접근할 수 없거나 필드가 존재하지 않을 경우 대체 값이 반환된다.
     */
    @Nullable
    public Object getValue(final String fieldName, final Object fallback) {
        try {
            return getValue(fieldName);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return fallback;
        }
    }

    /**
     * 지정된 필드 이름에 해당하는 필드에 값을 설정한다.
     *
     * @param fieldName 값을 설정할 필드의 이름. null이 아니어야 하며, 유효한 필드 이름이어야 한다.
     * @param value     설정할 값. null이어도 무방하며, 필드 타입과 호환 가능한 값이어야 한다.
     * @throws NoSuchFieldException   필드 이름에 해당하는 필드가 존재하지 않을 경우 발생한다.
     * @throws IllegalAccessException 필드가 접근 불가능한 상태일 경우 발생한다.
     */
    public void setValue(final String fieldName, final Object value)
            throws NoSuchFieldException, IllegalAccessException {
        assertFieldExists(fieldName);
        fields.get(fieldName).set(obj, value);
    }

    private void assertFieldExists(final String fieldName) throws NoSuchFieldException {
        if (!has(fieldName)) {
            throw new NoSuchFieldException("Field [" + fieldName + "] is not found.");
        }
    }

    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder();
        builder.append("{object=").append(obj).append(", fields={");

        if (!fields.isEmpty()) {
            boolean first = true;

            for (final Map.Entry<String, Field> entry : fields.entrySet()) {
                if (first) {
                    first = false;
                } else {
                    builder.append(", ");
                }
                builder.append(entry.getKey()).append("=");

                try {
                    builder.append(entry.getValue().get(obj));
                } catch (IllegalAccessException e) {
                    builder.append("<exception: ").append(e.getMessage()).append(">");
                }
            }
        }
        return builder.append("}}").toString();
    }

    private static final class Builder {

        private final Object obj;
        private final Map<String, Field> fields = new HashMap<>();

        private Builder(final Object obj) {
            this.obj = obj;
        }

        private FieldMap build(final Collection<String> fieldNames) {
            return obj == null ? new FieldMap(null, fields)
                    : buildInternal(obj.getClass(), fieldNames);
        }

        private FieldMap buildInternal(
                final Class<?> objType, final Collection<String> fieldNames) {
            if (objType == null) {
                return new FieldMap(obj, fields);
            }
            for (final Field field : objType.getDeclaredFields()) {
                final int modifiers = field.getModifiers();

                if (Modifier.isStatic(modifiers)) {
                    continue;
                }
                if (fieldNames == null) {
                    append(field);
                    continue;
                }
                if (fieldNames.contains(field.getName())) {
                    append(field);
                }
                if (fields.size() == fieldNames.size()) {
                    return new FieldMap(obj, fields);
                }
            }
            return buildInternal(objType.getSuperclass(), fieldNames);
        }

        private void append(final Field field) {
            if (field == null) {
                return;
            }
            final String fieldName = field.getName();

            if (!fields.containsKey(fieldName)) {
                field.setAccessible(true);
                fields.put(fieldName, field);
            }
        }
    }
}

