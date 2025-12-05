package kr.rsss.parking.iam.global.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PatchUtils {
    public static <T> void updateIfValidAndDifferent(Supplier<T> currentGetter, Consumer<T> currentSetter, T newValue) {
        if (newValue != null && !Objects.equals(currentGetter.get(), newValue)) {
            currentSetter.accept(newValue);
        }
    }

    public static <T, D> void updateTargetValueIfValidAndDifferent(Supplier<T> currentGetter,
                                                                   T newValue,
                                                                   Consumer<D> targetSetter,
                                                                   D replaceValue) {
        if (newValue != null && !Objects.equals(currentGetter.get(), newValue)) {
            targetSetter.accept(replaceValue);
        }
    }
}