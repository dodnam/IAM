package kr.rsss.parking.iam.domain.global.domain.security;

public interface PasswordMismatchingCountable {

    int getMismatchingCount();

    default boolean isMismatchingCountExceeded(int maxMismatchingCount) {
        return getMismatchingCount() >= maxMismatchingCount;
    }
}
