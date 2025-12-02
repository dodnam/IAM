package kr.rsss.parking.iam.global.domain.security;

public interface PasswordMismatchingCountable {

    int getPasswordFailedAttempts();

    default boolean isMismatchingCountExceeded(int maxMismatchingCount) {
        return getPasswordFailedAttempts() >= maxMismatchingCount;
    }
}
