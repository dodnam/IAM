package kr.rsss.parking.iam.domain.global.domain.security;

public interface PasswordMismatchingCountable {

    int getPasswordFailedAttempts();

    default boolean isMismatchingCountExceeded(int maxMismatchingCount) {
        return getPasswordFailedAttempts() >= maxMismatchingCount;
    }
}
