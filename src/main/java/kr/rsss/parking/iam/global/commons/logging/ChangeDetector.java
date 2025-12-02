package kr.rsss.parking.iam.global.commons.logging;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import kr.rsss.parking.iam.domain.parkinglot.model.HistoryAction;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 객체의 필드 변경사항을 감지하고 로깅하는 유틸리티 클래스
 */
@Slf4j
public class ChangeDetector {

    private static final String MODIFICATION_FIELD = "modification";
    public static final String CLASS_FIELD_SEPARATOR = " / ";
    private static final String BLANK = " ";

    public static <T> Map<String, ChangedValue> detectSave(T obj) {
        if (obj == null) {
            return new HashMap<>();
        }

        String changeValueClassName = getObjectClassName(obj);

        Map<String, ChangedValue> changedFields = new HashMap<>();
        changedFields.put(changeValueClassName, new ChangedValue(null, obj));

        return changedFields;
    }

    public static <T> Map<String, ChangedValue> detectDelete(T obj) {
        if (obj == null) {
            return new HashMap<>();
        }

        String changeValueClassName = getObjectClassName(obj);

        Map<String, ChangedValue> changedFields = new HashMap<>();
        changedFields.put(changeValueClassName, new ChangedValue(obj, null));

        return changedFields;
    }

    /**
     * 두 객체를 비교하여 변경된 필드만 Map으로 반환한다.
     *
     * @param oldObj 이전 객체
     * @param newObj 새 객체
     * @param <T>    객체 타입
     * @return 변경된 필드명과 [이전값, 새값]을 담은 Map
     * @throws IllegalArgumentException 두 객체가 서로 다른 클래스인 경우 발생
     */
    public static <T> Map<String, ChangedValue> detectChanges(T oldObj, T newObj) {
        if (oldObj == null && newObj == null) {
            return new HashMap<>();
        }

        if (oldObj == null || newObj == null) {
            throw new IllegalArgumentException("두 객체 중 하나만 null일 수 없습니다.");
        }

        Class<?> oldClass = oldObj.getClass();
        Class<?> newClass = newObj.getClass();

        if (!oldClass.equals(newClass)) {
            throw new IllegalArgumentException("두 객체는 같은 클래스여야 합니다.");
        }

        Map<String, ChangedValue> changedFields = new HashMap<>();

        try {
            for (Field field : oldClass.getDeclaredFields()) {
                field.setAccessible(true);
                Object oldValue = field.get(oldObj);
                Object newValue = field.get(newObj);

                if (field.getName().equals(MODIFICATION_FIELD)) {
                    continue;
                }

                if (!Objects.equals(oldValue, newValue)) {
                    String fieldName = getFieldName(field);
                    String classDescription = field.getDeclaringClass().getAnnotation(Schema.class).description();

                    changedFields.put(classDescription + CLASS_FIELD_SEPARATOR + fieldName, new ChangedValue(oldValue, newValue));
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("필드 접근 중 오류가 발생했습니다.", e);
        }

        return changedFields;
    }

    /**
     * 변경사항을 로그로 출력한다.
     *
     * @param changes 변경된 필드와 값을 담은 Map
     */
    public static void logChangesDetails(Map<String, ChangedValue> changes) {
        if (isChangesNothing(changes)) {
            return;
        }

        log.info("변경된 필드:");
        changes.forEach((field, value) ->
                log.info("{}: {} -> {}", field, value.getOldValue(), value.getNewValue())
        );
    }

    /**
     * 변경사항을 로그로 출력한다.
     *
     * @param changes 변경된 필드와 값을 담은 Map
     */
    public static String logChangesSimple(Map<String, ChangedValue> changes) {
        if (isChangesNothing(changes)) {
            return null;
        }

        String commonPrefix = getCommonPrefix(changes.keySet());
        String changedDescriptions = changes.keySet().stream()
                .filter(key -> key.contains(CLASS_FIELD_SEPARATOR))
                .map(key -> key.split(CLASS_FIELD_SEPARATOR, 2)[1])
                .collect(Collectors.joining(", "));

        log.info("{} [{}] {}", commonPrefix.replace(CLASS_FIELD_SEPARATOR, BLANK), changedDescriptions, HistoryAction.UPDATE.getDescription());
        return String.format("%s [%s] %s", commonPrefix.replace(CLASS_FIELD_SEPARATOR, BLANK), changedDescriptions, HistoryAction.UPDATE.getDescription());
    }

    public static String logInsertSimple(Map<String, ChangedValue> changes) {
        if (isChangesNothing(changes)) {
            return null;
        }

        Map<String, ChangedValue> filteredInsert = changes.entrySet()
                .stream()
                .filter(entry -> entry.getValue().getOldValue() == null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        String insertedDescriptions = String.join(", ", filteredInsert.keySet());

        log.info("{} {}", insertedDescriptions, HistoryAction.INSERT.getDescription());
        return String.format("%s %s", insertedDescriptions, HistoryAction.INSERT.getDescription());
    }

    public static String logDeleteSimple(Map<String, ChangedValue> changes) {
        if (isChangesNothing(changes)) {
            return null;
        }

        Map<String, ChangedValue> filteredDelete = changes.entrySet()
                .stream()
                .filter(entry -> entry.getValue().getOldValue() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        String deletedDescriptions = String.join(", ", filteredDelete.keySet());

        log.info("{} {}", deletedDescriptions, HistoryAction.DELETE.getDescription());
        return String.format("%s %s", deletedDescriptions, HistoryAction.DELETE.getDescription());
    }

    private static boolean isChangesNothing(Map<String, ChangedValue> changes) {
        if (changes == null || changes.isEmpty()) {
            log.info("내용이 없습니다.");
            return true;
        }

        return false;
    }

    /**
     * 변경사항을 문자열로 반환한다.
     *
     * @param changes 변경된 필드와 값을 담은 Map
     * @return 변경사항을 포맷팅한 문자열
     */
    public String formatChanges(Map<String, ChangedValue> changes) {
        if (changes.isEmpty()) {
            return "변경된 내용이 없습니다.";
        }

        return changes.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue().getOldValue() + " -> " + entry.getValue().getNewValue())
                .collect(Collectors.joining("\n"));
    }

    @NotNull
    private static String getFieldName(Field field) {
        Schema schema = field.getAnnotation(Schema.class);

        return Optional.ofNullable(schema)
                .map(Schema::description)
                .orElse(field.getName());
    }

    /**
     * @param fieldName 필드 이름
     * @return 필드의 @Schema description 값. 만약 없으면 필드 이름 반환.
     */
    private static String getFieldDescription(Class<?> objClass, String fieldName) {
        try {
            Field field = objClass.getDeclaredField(fieldName);

            return getFieldName(field);
        } catch (NoSuchFieldException e) {
            // 필드가 없을 경우 예외 처리
            log.warn("Field '{}' not found in the class.", fieldName);
        }

        return fieldName;
    }

    private static String getObjectClassName(Object obj) {
        return Optional.of(obj)
                .map(Object::getClass)
                .map(c -> c.getAnnotation(Schema.class))
                .map(Schema::description)
                .orElse(obj.getClass().getSimpleName());
    }

    private static String getCommonPrefix(Set<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return "";
        }

        List<String> commonPrefixList = new ArrayList<>();
        for (String key : keys) {
            String[] parts = key.split(CLASS_FIELD_SEPARATOR, 2);

            if (parts.length > 1) {
                commonPrefixList.add(parts[0]);
            }
        }

        return commonPrefixList.stream().distinct()
                .collect(Collectors.joining(", "));
    }

    /**
     * 변경된 값을 저장하는 내부 클래스
     */
    @Getter
    public static class ChangedValue {
        private final Object oldValue;
        private final Object newValue;

        public ChangedValue(Object oldValue, Object newValue) {
            this.oldValue = oldValue;
            this.newValue = newValue;
        }

        @Override
        public String toString() {
            return oldValue + " -> " + newValue;
        }
    }
}