package kr.rsss.parking.iam.domain.global.commons.lang.map;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.commons.lang.Delta;
import lombok.NonNull;

import java.util.*;

/**
 * DataMap 클래스는 String 키와 Object 값을 가지는 HashMap을 확장한 클래스이다. 데이터 병합과 비교를 위한 기능을 제공한다.
 * <p>
 * 주요 기능: - 다른 Map의 데이터를 병합하여 기존 데이터에 추가하거나 덮어쓴다. - 두 Map 객체 간의 차이점을 찾아 Delta 객체 목록으로 반환한다.
 */
public final class DataMap extends HashMap<String, Object> {

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

    /**
     * 주어진 맵을 현재 객체와 병합하는 메서드. 병합 과정에서 키에 대한 덮어쓰기 여부는 파라미터로 제어할 수 있다.
     *
     * @param other     병합하고자 하는 맵. null인 경우 메서드는 아무 작업도 수행하지 않는다.
     * @param overrides true인 경우 기존 키의 값을 새로운 값으로 덮어쓴다. false인 경우 기존 키에 대한 값은 유지한다.
     */
    public void merge(final Map<String, Object> other, final boolean overrides) {
        if (other == null) {
            return;
        }
        for (final String key : other.keySet()) {
            if (overrides || !containsKey(key)) {
                put(key, other.get(key));
            }
        }
    }

    /**
     * 현재 객체와 주어진 맵 간의 차이점을 계산하고, 해당 차이점을 Delta 객체의 리스트로 반환한다.
     *
     * @param other 비교 대상이 되는 맵. 이 맵의 키와 값이 현재 객체와 비교되어 변경된 부분이 Delta 목록으로 반환된다. null이 아니어야 한다.
     * @return 두 맵 간의 차이점을 나타내는 Delta 객체 리스트. 변경 사항이 없으면 빈 리스트를 반환한다.
     */
    public List<Delta> diff(@NonNull final Map<String, Object> other) {
        final List<Delta> deltas = new ArrayList<>();
        diff(deltas, "", other, this);
        return deltas;
    }

    private static boolean diff(final List<Delta> deltas, final String parentAndDot,
                                final Map<?, ?> oldMap, final Map<?, ?> newMap) {
        final Set<Object> keys = new HashSet<>();

        keys.addAll(newMap.keySet());
        keys.addAll(oldMap.keySet());

        for (final Object key : keys) {
            if (!(key instanceof String)) {
                return false;
            }
            final String path = parentAndDot + key;
            final Object newValue = newMap.get(key);
            final Object oldValue = oldMap.get(key);

            if (Objects.equals(oldValue, newValue)) {
                continue;
            }
            if (oldValue instanceof Map && newValue instanceof Map && diff(
                    deltas, path + ".", (Map<?, ?>) oldValue, (Map<?, ?>) newValue)) {
                continue;
            }
            deltas.add(new Delta(path, oldValue, newValue));
        }
        return true;
    }
}

